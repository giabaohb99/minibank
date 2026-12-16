# Thiết kế 01: Kiến trúc tổng thể

Tài liệu này trả lời: hệ thống gồm những khối nào, khối nào nói chuyện với khối nào, và kiến trúc lớn dần ra sao qua từng giai đoạn. Chi tiết từng khối ở các tài liệu 02-08 cùng thư mục.

## 1. Vì sao cần tài liệu kiến trúc

- Người mới (hoặc chính mình sau 3 tháng) đọc 10 phút là biết code nào nằm đâu, request đi qua đâu.
- Câu phỏng vấn "vẽ kiến trúc hệ thống anh đã làm" chiếm 15-30 phút ở hầu hết vòng backend. Tài liệu này là bản để luyện vẽ lại trên bảng.
- Mỗi lần tách hay gộp một khối đều phải có lý do. Lý do ghi vào ADR, tài liệu này chỉ ghi kết quả.

## 2. Sơ đồ ngữ cảnh (ai dùng hệ thống)

```
   [Khách hàng]        [Giao dịch viên]      [Kiểm soát viên]
   app/web (ngoài      hệ thống quầy          hệ thống quầy
    phạm vi)                 \                    /
          \                   \                  /
           +-------------> [ MiniBank API ] <---+
                                 |    \
                     SMS/email (giả lập)  Napas (giả lập, GĐ4)
```

MiniBank chỉ làm phía server (API). Không làm giao diện; gọi bằng Postman và Swagger.

## 3. Hiện tại: modular monolith (GĐ2-GĐ3)

Một ứng dụng Spring Boot duy nhất, bên trong chia module rõ ràng. Đây là kiến trúc đang chạy trong `spring-api/`.

```
                Postman / Swagger
                        |
                        v  HTTP :8080
+----------------------------------------------------------------+
|  spring-api (một tiến trình Java)                               |
|                                                                 |
|  Tầng middleware: RequestIdFilter -> RateLimitFilter ->         |
|                   (Security, F6) -> AccessLogInterceptor        |
|                         |                                       |
|  +-----------+  +---------+  +--------+  +----------+  +-----+  |
|  | customer  |  | account |  | ledger |  | transfer |  | iam |  |
|  | api       |  | api     |  |        |  | api      |  | api |  |
|  | app       |  | app     |  | app    |  | app      |  | app |  |
|  | domain    |  | domain  |  | domain |  | domain   |  | dom |  |
|  +-----------+  +---------+  +--------+  +----------+  +-----+  |
|                                                                 |
|  shared: web (lỗi, request id), ratelimit, error                |
+----------------------------------------------------------------+
           |                                  |
           v  JDBC (Hikari, 10 kết nối)       v  Lettuce
     [ MySQL 8.4 ]                      [ Redis 7.4 ]
   nguồn sự thật: khách, tài khoản,    rate limit, idempotency,
   sổ cái, lệnh chuyển                 OTP, cache biểu phí, token thu hồi
```

### Vì sao chưa tách microservice

| Tiêu chí | Monolith chia module | Microservice |
|---|---|---|
| Chuyển tiền trong một transaction DB | Có, đơn giản | Không, phải dùng Saga |
| Số thứ phải vận hành | 1 app + MySQL + Redis | N app + gateway + Kafka + tracing |
| Debug | Một log, một stack trace | Nhiều log, cần trace phân tán |
| Triển khai độc lập từng phần | Không | Có |
| Mở rộng riêng phần nặng | Không | Có |

Ở quy mô MiniBank (một đội, 50.000 khách), monolith thắng gần hết. Chia module ngay từ đầu để sau này tách phần nào cũng chỉ cần nhấc một thư mục ra.

## 4. Bản đồ module

| Module | Trách nhiệm | Gọi tới | Dữ liệu sở hữu |
|---|---|---|---|
| `customer` | Hồ sơ khách hàng, CCCD | (không có) | `customers` |
| `account` | Mở, phong tỏa, hạn mức | customer | `accounts` |
| `ledger` | Bút toán kép, cửa duy nhất để đổi số dư | account | `journal_entries`, `postings` |
| `transfer` | Lệnh chuyển, phí, idempotency, OTP, duyệt | account, ledger, fee | `transfers` |
| `fee` | Biểu phí, cache | (không có) | `fee_rules` |
| `iam` | Người dùng, đăng nhập, vai trò | customer | `users` |
| `shared` | Hạ tầng web dùng chung | (không có) | (không có) |

Luật:
- Mỗi bảng chỉ có **một** module được ghi. Module khác muốn dữ liệu thì gọi service của module sở hữu.
- Phụ thuộc chỉ đi một chiều, không vòng. Hai module phải gọi lẫn nhau thì gộp, hoặc tách phần chung ra, hoặc dùng sự kiện.

## 5. Đường đi của một lệnh chuyển tiền (F4)

```
POST /api/v1/transfers  (Idempotency-Key: 7f3e...)
  1. RequestIdFilter      gắn X-Request-Id vào MDC
  2. RateLimitFilter      Redis: còn lượt ghi không?            -> 429
  3. Security (F6)        JWT hợp lệ? vai trò?                  -> 401/403
  4. Controller           @Valid body                            -> 400
  5. TransferService      Redis SET NX idem:...                  -> trả kết quả cũ / 409
     @Transactional {
  6.   khóa 2 tài khoản   SELECT ... FOR UPDATE, id nhỏ trước
  7.   kiểm luật          FROZEN? đủ tiền? quá hạn mức?           -> 422
  8.   LedgerService      ghi journal_entry + 3 posting, cập nhật balance
  9.   lưu Transfer       có unique (maker_id, idempotency_key)
     } COMMIT             MySQL giải phóng khóa
 10. Response 201         AccessLogInterceptor ghi 1 dòng log có thời gian xử lý
```

Lỗi ở bước 6-9 thì toàn bộ rollback, không có tiền nào bị trừ dở (T02).

## 6. Kiến trúc đích (GĐ4-GĐ5)

Chỉ tách khi có lý do cụ thể. Mỗi lần tách là một ADR.

```
                       [API Gateway] ---- [Keycloak]
                      /      |       \
      [core-service]   [interbank-service] ---- [napas-simulator]
  (customer, account,          |
   ledger, transfer)           |
     |  outbox                 |
     v                         v
   [ Kafka ] <-----------------+
     |            \                \
     v             v                v
[notification]  [audit-service]  [search-indexer] --> [Elasticsearch]
                                      
[batch-service: tiết kiệm, đối soát cuối ngày]

Quan sát: OpenTelemetry -> Prometheus/Grafana, log JSON -> ELK
```

| Tách ra | Lý do đủ để tách |
|---|---|
| `interbank-service` | Gọi đối tác chậm, hay lỗi, cần cô lập và retry riêng; mô phỏng Saga |
| `notification` | Không được làm chậm lệnh chuyển; nhận sự kiện qua Kafka |
| `audit-service` | Ghi chỉ thêm, phân quyền đọc riêng, giữ lâu năm |
| `search-indexer` + Elasticsearch | Tìm kiếm full-text, không làm nặng MySQL |
| `batch-service` | Chạy đêm, tốn tài nguyên, không được tranh với API ban ngày |

Phần lõi tiền (`account`, `ledger`, `transfer`) **giữ chung một service và một database**, vì chúng cần transaction chung.

## 7. Các thuộc tính chất lượng và cách đạt

| Thuộc tính | Mục tiêu MiniBank | Cách đạt | Tài liệu |
|---|---|---|---|
| Đúng về tiền | Không mất, không nhân đôi tiền | Bút toán kép, transaction, khóa, idempotency, ràng buộc DB | [03](03-co-so-du-lieu.md) |
| Bảo mật | Khách chỉ thấy dữ liệu của mình | JWT, kiểm quyền sở hữu, che dữ liệu, OTP | [07](07-bao-mat.md) |
| Hiệu năng | Sao kê 10.000 dòng < 200 ms | Index, phân trang con trỏ, cache | [03](03-co-so-du-lieu.md), [04](04-redis-va-cache.md) |
| Sẵn sàng | Redis chết vẫn phục vụ | Fail-open có chủ đích, timeout, readiness | [ADR-0006](../adr/0006-rate-limit-redis-fail-open.md), [08](08-quan-sat-va-van-hanh.md) |
| Truy vết | Từ một lỗi khách báo, tìm ra mọi log liên quan | X-Request-Id, sau là traceId | [02](02-tang-middleware.md), [08](08-quan-sat-va-van-hanh.md) |
| Dễ mở rộng | Thêm module không sửa module cũ | Chia module, phụ thuộc một chiều, sự kiện | [05](05-event-driven.md) |

## 8. Câu hỏi phỏng vấn

1. **Vì sao chọn monolith?** Một đội nhỏ, cần transaction chung cho tiền. Chia module để tách sau. Nêu được cái giá của microservice (Saga, vận hành, debug).
2. **Khi nào tách service?** Khi có lý do đo được: phần đó cần mở rộng riêng, triển khai riêng, cô lập lỗi (ví dụ gọi Napas), hoặc đội khác sở hữu.
3. **Làm sao giữ ranh giới module trong monolith?** Package theo module, luật phụ thuộc, mỗi bảng một chủ, kiểm tự động bằng ArchUnit hoặc Spring Modulith.
4. **Vẽ đường đi một request chuyển tiền.** Theo mục 5, nêu được chỗ nào trả lỗi gì.
5. **Nếu 50.000 khách thành 5 triệu khách thì đổi gì trước?** Đo trước. Thường là: read replica cho sao kê, partition bảng postings, cache, rồi mới tách service.

## 9. Đọc thêm

- C4 model (cách vẽ sơ đồ kiến trúc theo cấp): https://c4model.com
- Martin Fowler, "MonolithFirst": https://martinfowler.com/bliki/MonolithFirst.html
- Spring Modulith: https://spring.io/projects/spring-modulith
- Alex Xu, *System Design Interview* tập 1-2 (ByteByteGo)
- Martin Kleppmann, *Designing Data-Intensive Applications*
