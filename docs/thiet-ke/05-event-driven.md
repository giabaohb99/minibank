# 05. Kiến trúc hướng sự kiện (event-driven)

Trạng thái: thiết kế cho GĐ2 (sự kiện trong monolith) và GĐ4 (Outbox, Kafka, Saga). Tài liệu sống.

Liên quan: [kiến trúc tổng thể](01-kien-truc-tong-the.md), [cơ sở dữ liệu](03-co-so-du-lieu.md), [Elasticsearch](06-elasticsearch-va-tim-kiem.md), [mô tả bài toán](../01-mo-ta-bai-toan.md) (T10, T11), [quy ước đặt tên](../quy-uoc/).

## 1. Vì sao cần

Chuyển tiền xong thì còn nhiều việc phải làm theo: báo biến động số dư, ghi audit, cập nhật chỉ mục tìm kiếm, cộng điểm thưởng... Nếu `TransferService` tự gọi lần lượt từng việc:
- Service chuyển tiền phải biết mọi module khác. Thêm một việc mới là phải sửa luồng chuyển tiền.
- Cổng SMS chậm 5 giây thì lệnh chuyển cũng chậm 5 giây.
- Cổng SMS lỗi thì không rõ có nên rollback lệnh chuyển hay không (câu trả lời là không).

Hướng sự kiện đổi cách nghĩ: module chuyển tiền chỉ **thông báo** "đã chuyển xong". Ai quan tâm thì tự nghe và tự xử lý.

## 2. Khái niệm cốt lõi

### 2.1. Sự kiện và lệnh

| | Lệnh (command) | Sự kiện (event) |
|---|---|---|
| Ý nghĩa | "Hãy làm việc này" | "Việc này đã xảy ra" |
| Tên | Động từ mệnh lệnh: `TransferMoney` | Quá khứ: `TransferCompleted`, `AccountFrozen` |
| Người nhận | Đúng một, có thể từ chối | Không biết trước, từ 0 tới nhiều; không từ chối được sự thật đã xảy ra |
| Ràng buộc | Người gửi phụ thuộc người nhận | Người gửi không biết người nghe |

### 2.2. Sự kiện trong một ứng dụng (monolith, GĐ2)
- Spring có sẵn: `ApplicationEventPublisher.publishEvent(new TransferCompleted(...))`, và bên nghe dùng `@EventListener`.
- `@EventListener` chạy **đồng bộ, trong cùng transaction**. Bên nghe ném lỗi thì cả lệnh chuyển rollback. Thường đó không phải điều mình muốn.
- `@TransactionalEventListener(phase = AFTER_COMMIT)`: chỉ chạy khi transaction đã commit thành công. Hợp cho việc gửi thông báo, xóa cache.
- Nhược điểm: app chết ngay sau commit và trước khi listener chạy thì sự kiện **mất**, vì nó chỉ nằm trong bộ nhớ. Muốn không mất thì dùng Outbox (mục 2.4).

### 2.3. Vấn đề ghi kép (dual write)
Code dạng:
```
@Transactional
transfer() {
    ledger.post(...);              // ghi MySQL
    kafka.send("transfer-completed", ...);   // ghi Kafka
}
```
Có hai hệ thống nhưng không có transaction chung. Các trường hợp hỏng:
- Gửi Kafka xong rồi MySQL rollback: thông báo "đã chuyển" cho lệnh không hề xảy ra.
- MySQL commit xong rồi app chết trước khi gửi Kafka: tiền đã chuyển nhưng không ai được báo.
- Gửi Kafka bị timeout nhưng thực ra đã tới: gửi lại thì bị trùng.

### 2.4. Transactional Outbox
- Ghi sự kiện vào bảng `outbox_events` **trong cùng transaction** với nghiệp vụ. Hai việc cùng commit hoặc cùng rollback.
- Một tiến trình riêng (relay) đọc các dòng chưa gửi, đẩy sang Kafka, rồi đánh dấu `published_at`.

```sql
CREATE TABLE outbox_events (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    aggregate_type  VARCHAR(50)  NOT NULL,   -- TRANSFER, ACCOUNT
    aggregate_id    VARCHAR(50)  NOT NULL,   -- dùng làm key của message Kafka
    event_type      VARCHAR(100) NOT NULL,   -- TransferCompleted
    payload         JSON         NOT NULL,
    created_at_epoch_us    BIGINT  NOT NULL,
    published_at_epoch_us  BIGINT  NULL,
    CONSTRAINT pk_outbox_events PRIMARY KEY (id),
    INDEX ix_outbox_events_published_at_id (published_at, id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
```

Có hai cách làm relay:

| Cách | Làm thế nào | Ưu | Nhược |
|---|---|---|---|
| Polling | Job đọc `WHERE published_at IS NULL ORDER BY id LIMIT 100`, gửi, cập nhật | Đơn giản, chỉ cần Spring | Trễ theo chu kỳ quét, tải thêm lên DB. Chạy nhiều bản thì phải chia việc (`FOR UPDATE SKIP LOCKED`) |
| CDC (Debezium) | Đọc binlog MySQL, đẩy dòng mới của bảng outbox sang Kafka | Trễ thấp, không truy vấn thêm | Thêm Kafka Connect và Debezium phải vận hành |

Relay giao **ít nhất một lần** (at-least-once): gửi xong mà chưa kịp đánh dấu thì lần sau gửi lại. Vì vậy bên nhận **bắt buộc** phải idempotent.

### 2.5. Kafka: phần cơ bản
- **Topic**: kênh sự kiện, là một nhật ký chỉ ghi thêm. Quy ước tên: `minibank.<module>.<sự-kiện>.v<N>`, ví dụ `minibank.transfer.transfer-completed.v1`.
- **Partition**: topic chia thành nhiều phần để chạy song song. **Thứ tự chỉ được bảo đảm trong một partition.**
- **Key**: message cùng key luôn vào cùng partition. MiniBank dùng `accountId` hoặc `transferId` làm key, để các sự kiện của cùng một đối tượng giữ đúng thứ tự.
- **Offset**: vị trí của message trong partition. Consumer tự lưu (commit) offset đã xử lý tới đâu.
- **Consumer group**: các consumer cùng group chia nhau partition. Mỗi partition chỉ một consumer trong group đọc. Hai group khác nhau (ví dụ `notification` và `audit`) cùng nhận đủ mọi message.
- **Retention**: Kafka giữ message theo thời gian hoặc dung lượng, kể cả khi đã đọc. Nhờ vậy đọc lại được (replay).

### 2.6. Kafka: phần nâng cao

| Chủ đề | Ý chính |
|---|---|
| `acks=all` + `min.insync.replicas=2` (với replication factor 3) | Producer chỉ coi là gửi thành công khi đủ replica đã nhận. Mất một broker không mất dữ liệu |
| Idempotent producer (`enable.idempotence=true`, mặc định từ Kafka 3.0) | Producer tự thử lại mà không tạo bản trùng trong partition |
| At-most-once / at-least-once / exactly-once | Commit offset trước khi xử lý thì có thể mất. Sau khi xử lý thì có thể trùng. Exactly-once của Kafka (transactions) chỉ trọn vẹn trong vòng đọc Kafka → ghi Kafka. Khi ghi ra DB ngoài thì vẫn phải tự idempotent |
| Rebalance | Consumer vào hoặc ra khỏi group thì partition được chia lại, việc xử lý tạm dừng. Xử lý một message quá `max.poll.interval.ms` thì bị coi là chết |
| Hot partition | Một key quá nhiều sự kiện (ví dụ tài khoản thu hộ của một siêu thị) làm một partition quá tải. Cách xử lý: tách key, hoặc chấp nhận vì đó là cái giá của thứ tự |
| Compacted topic | Chỉ giữ message mới nhất của mỗi key. Hợp cho dạng "trạng thái hiện tại", ví dụ biểu phí |
| Lag | Khoảng cách giữa offset mới nhất và offset consumer đã xử lý. Đây là metric quan trọng nhất cần giám sát |

### 2.7. Consumer idempotent
- Mỗi sự kiện có `eventId` (UUID).
- Bên nhận ghi `eventId` vào bảng `processed_events (event_id PK)` **trong cùng transaction** với việc mình làm. Trùng khóa chính nghĩa là đã xử lý rồi, bỏ qua.
- Hoặc thiết kế thao tác vốn idempotent, ví dụ `UPSERT` theo khóa tự nhiên.

### 2.8. Thử lại và DLQ
- Lỗi tạm thời (mạng, timeout): thử lại vài lần, có giãn cách (backoff).
- Lỗi vĩnh viễn (payload hỏng, vi phạm luật): đừng thử mãi, vì nó chặn cả partition. Chuyển sang **DLQ** (dead letter queue): topic cùng tên thêm hậu tố `.dlq`, ví dụ `minibank.transfer.transfer-completed.v1.dlq`. Có cảnh báo, người xử lý rồi phát lại.
- Spring Kafka: `DefaultErrorHandler` + `DeadLetterPublishingRecoverer`. Hậu tố mặc định của Spring khác (`-dlt`), nên phải cấu hình lại tên đích theo quy ước của MiniBank.

### 2.9. Saga
Giao dịch trải qua nhiều service không dùng được transaction của DB. Saga chia thành chuỗi bước cục bộ; bước sau lỗi thì chạy **bước bù** (compensation) cho các bước trước.

| Kiểu | Cách chạy | Ưu | Nhược |
|---|---|---|---|
| Choreography (tự nhảy) | Mỗi service nghe sự kiện rồi phát sự kiện tiếp | Không có điểm trung tâm | Khó nhìn toàn cảnh, dễ thành vòng lặp |
| Orchestration (nhạc trưởng) | Một bộ điều phối giữ trạng thái và ra lệnh từng bước | Luồng rõ, dễ theo dõi timeout | Bộ điều phối là thêm một thành phần |

MiniBank chọn **orchestration** cho chuyển liên ngân hàng, vì cần theo dõi timeout và trạng thái rõ ràng.

### 2.10. CQRS (vừa đủ)
- Tách mô hình ghi (chuẩn hóa, có ràng buộc, ở MySQL) và mô hình đọc (dàn sẵn cho màn hình, có thể nằm ở bảng khác hoặc ở Elasticsearch).
- Mô hình đọc được cập nhật bằng sự kiện, nên **trễ một chút** (eventual consistency).
- Chỉ dùng khi đọc và ghi khác nhau thật sự. Ở MiniBank là sao kê dài và tìm kiếm, không phải số dư.

### 2.11. Thay đổi cấu trúc sự kiện (schema evolution)
- Payload luôn có `eventId` (UUID), `occurred_at_epoch_us` (micro giây epoch, [ADR-0007](../adr/0007-thoi-gian-epoch-micro-va-gio-viet-nam.md)), `aggregateId`, `version`.
- Thay đổi tương thích ngược (thêm trường có giá trị mặc định): giữ `v1`. Bên nhận bỏ qua trường lạ.
- Thay đổi phá vỡ (đổi tên, đổi kiểu, xóa trường): tạo topic `v2`, phát song song một thời gian, rồi mới tắt `v1`.
- Schema Registry (Avro, Protobuf, JSON Schema) kiểm tính tương thích ngay lúc producer gửi. Khái niệm này nên biết; MiniBank bắt đầu với JSON và test hợp đồng.

## 3. Áp dụng vào MiniBank

### 3.1. Luồng chuyển tiền và các bên nghe

```
 Khách ──POST /transfers──▶ [transfer] ──┐  một transaction MySQL
                                         ├─ ghi postings, cập nhật số dư (ledger)
                                         ├─ ghi transfers (COMPLETED)
                                         └─ ghi outbox_events (TransferCompleted)
                                                       │
                                   relay (polling / Debezium)
                                                       ▼
                       Kafka topic: minibank.transfer.transfer-completed.v1
                       (key = transferId hoặc accountId)
                     ┌─────────────────┼──────────────────┐
                     ▼                 ▼                  ▼
            group: notification   group: audit       group: search-indexer
            gửi SMS/email giả     ghi audit_logs     cập nhật index
            (processed_events)    (chỉ thêm)         minibank-statements
                     │                 │                  │
                     └── lỗi vĩnh viễn ──▶ ...transfer-completed.v1.dlq
```

### 3.2. Danh sách sự kiện dự kiến

| Sự kiện | Topic | Key | Ai nghe | Giai đoạn |
|---|---|---|---|---|
| `TransferCompleted` | `minibank.transfer.transfer-completed.v1` | accountId nguồn | notification, audit, search | GĐ2 (in-process), GĐ4 (Kafka) |
| `AccountFrozen` | `minibank.account.account-frozen.v1` | accountId | notification, audit | GĐ4 |
| `CustomerUpdated` | `minibank.customer.customer-updated.v1` | customerId | search (tìm khách hàng) | GĐ4 |
| `InterbankTransferRequested` / `...Settled` / `...Failed` | `minibank.interbank.*.v1` | transferId | bộ điều phối Saga | GĐ4 |
| `FeeRuleChanged` | `minibank.fee.fee-rule-changed.v1` (compacted) | loại phí | các service cần biểu phí | GĐ4 |

### 3.3. Gắn với tình huống
- **T10, Napas không phản hồi sau khi đã trừ tiền.** Saga orchestration:
  1. Trừ tiền và ghi vào tài khoản trung gian "chờ quyết toán liên ngân hàng".
  2. Gửi lệnh sang napas-simulator.
  3. Napas thành công thì ghi sổ chuyển sang tài khoản thanh toán bù trừ.
  4. Napas báo lỗi, hoặc quá thời gian chờ mà tra cứu lại vẫn lỗi, thì chạy **bút toán đảo** để hoàn tiền.
  - Không có "rollback" thật. Mọi bước bù đều là bút toán mới ghi vào sổ cái.
- **T11, Kafka gửi trùng sự kiện.** Bảng `processed_events` chặn. Test bằng cách đẩy cùng một message hai lần và kiểm khách chỉ nhận một thông báo.
- **Audit (GĐ5)**: bảng audit chỉ cho INSERT. User DB của consumer không có quyền UPDATE/DELETE trên bảng này.

## 4. Cách làm từng bước

### GĐ2: sự kiện trong một ứng dụng
1. Tạo record `TransferCompleted(UUID eventId, Instant occurredAt, Long transferId, ...)` trong package `transfer.domain.event`.
2. `TransferService` gọi `publisher.publishEvent(...)` trong transaction.
3. Module `notification` nghe bằng `@TransactionalEventListener(phase = AFTER_COMMIT)` và chỉ ghi log (giả lập SMS).
4. Test: lệnh chuyển bị rollback thì không có log thông báo.

### GĐ4: Outbox + Kafka
1. Thêm Kafka vào `compose.yaml` (chế độ KRaft, không cần ZooKeeper). Thêm `spring-kafka`.
2. Migration tạo `outbox_events`. Đổi bước 2 của GĐ2 thành ghi một dòng outbox.
3. Relay polling: `@Scheduled` mỗi 500 ms, `SELECT ... WHERE published_at IS NULL ORDER BY id LIMIT 100 FOR UPDATE SKIP LOCKED`, gửi với `acks=all`, rồi cập nhật `published_at`.
4. Consumer: `@KafkaListener(topics = "minibank.transfer.transfer-completed.v1", groupId = "notification")`, bảng `processed_events`, `DefaultErrorHandler` với 3 lần thử lại rồi chuyển `.dlq`.
5. Test với Testcontainers Kafka:
   - Gửi trùng một sự kiện → chỉ xử lý một lần.
   - Payload hỏng → nằm ở DLQ.
   - Tắt app giữa chừng → khởi động lại không mất sự kiện.
6. Đo và theo dõi consumer lag.
7. Sau đó thay polling bằng Debezium (outbox event router) và so sánh độ trễ.

### GĐ4: Saga liên ngân hàng
1. Bảng `interbank_transfers` có trạng thái `REQUESTED → DEBITED → SENT → SETTLED | COMPENSATED`.
2. Bộ điều phối nghe kết quả và có job quét lệnh quá hạn ở trạng thái `SENT`.
3. napas-simulator có công tắc: trả thành công, trả lỗi, im lặng.
4. Test cả 3 nhánh. Kiểm tổng Nợ = tổng Có sau mỗi nhánh.

## 5. Lỗi hay gặp và đánh đổi
- Gửi Kafka bên trong `@Transactional` (ghi kép).
- Consumer không idempotent, vì nghĩ rằng "Kafka exactly-once" lo hết.
- Thử lại vô hạn một message hỏng làm tắc cả partition.
- Dùng key ngẫu nhiên nên mất thứ tự sự kiện của cùng một tài khoản.
- Payload chứa dữ liệu nhạy cảm (CCCD đầy đủ). Sự kiện được giữ lâu và nhiều bên đọc, nên chỉ đưa thứ cần thiết.
- Đổi cấu trúc payload mà không tăng phiên bản.
- Lạm dụng sự kiện cho mọi thứ. Luồng khó theo dõi, khó debug. Việc cần kết quả ngay thì gọi trực tiếp.
- Đánh đổi chung: hệ thống lỏng ràng buộc và chịu lỗi tốt hơn, đổi lại phải chấp nhận nhất quán sau (eventual consistency), thêm hạ tầng, và cần tracing để theo dấu một yêu cầu qua nhiều service.

## 6. Câu hỏi phỏng vấn
1. **Dual write là gì, sửa thế nào?** Ghi hai hệ thống không cùng transaction. Sửa bằng Outbox hoặc CDC.
2. **`@EventListener` và `@TransactionalEventListener` khác gì?** Cái sau chạy theo pha của transaction, thường là sau commit. Nhưng sự kiện vẫn chỉ nằm trong bộ nhớ.
3. **Kafka bảo đảm thứ tự thế nào?** Chỉ trong một partition. Muốn giữ thứ tự cho một đối tượng thì dùng cùng key.
4. **At-least-once nghĩa là gì với bên nhận?** Có thể nhận trùng, nên bên nhận phải idempotent (`processed_events`, upsert).
5. **`acks=all` có đủ để không mất dữ liệu không?** Phải đi kèm `min.insync.replicas` lớn hơn 1 và replication factor đủ lớn.
6. **Message lỗi mãi thì làm sao?** Thử lại có giới hạn và backoff, rồi chuyển DLQ, cảnh báo, xử lý và phát lại.
7. **Saga khác transaction phân tán (2PC) thế nào?** Saga không khóa tài nguyên lâu và có bước bù. Đổi lại, có lúc dữ liệu ở trạng thái trung gian. 2PC khóa tài nguyên và phụ thuộc bộ điều phối.
8. **Choreography hay orchestration cho chuyển liên ngân hàng?** Orchestration, vì cần theo dõi trạng thái và timeout rõ ràng.
9. **Hot partition là gì?** Một key quá nhiều sự kiện, một partition quá tải. Xử lý bằng cách đổi cách chọn key, hoặc chấp nhận để giữ thứ tự.
10. **Đổi cấu trúc sự kiện mà không làm hỏng bên nghe?** Thay đổi tương thích ngược thì giữ phiên bản. Thay đổi phá vỡ thì sang topic `v2`, phát song song một thời gian. Schema Registry kiểm tương thích.

## 7. Đọc thêm
- Chris Richardson, microservices.io:
  - Transactional Outbox: https://microservices.io/patterns/data/transactional-outbox.html
  - Saga: https://microservices.io/patterns/data/saga.html
  - CQRS: https://microservices.io/patterns/data/cqrs.html
- Tài liệu Apache Kafka: https://kafka.apache.org/documentation/
- Confluent Developer (khóa Kafka 101, Kafka internals, event sourcing, miễn phí): https://developer.confluent.io/
- Spring for Apache Kafka: https://docs.spring.io/spring-kafka/reference/
- Spring, transaction-bound events: https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html
- Debezium, outbox event router: https://debezium.io/documentation/
- Martin Kleppmann, *Designing Data-Intensive Applications*: chương về stream processing và về tính nhất quán.
