# 06. Elasticsearch và tìm kiếm

Trạng thái: thiết kế cho GĐ4 (tìm kiếm nghiệp vụ) và GĐ3 (ELK cho log). Chưa làm. Tài liệu sống.

Liên quan: [cơ sở dữ liệu](03-co-so-du-lieu.md), [event-driven](05-event-driven.md), [quan sát và vận hành](08-quan-sat-va-van-hanh.md), [đặc tả F5](../02-dac-ta-api-spring.md).

## 1. Vì sao cần

Hai nhu cầu tìm kiếm mà MySQL làm kém:

1. **Giao dịch viên tìm khách hàng** bằng cách gõ "nguyen van an" (không dấu, sai thứ tự, thiếu chữ) hoặc vài số cuối điện thoại. `LIKE '%an%'` không dùng được index, quét cả bảng 50.000 khách. Nó cũng không hiểu "an" và "An" và "Ân" là gần nhau.
2. **Khách tìm giao dịch theo nội dung chuyển khoản** trong sao kê nhiều năm, ví dụ "tien nha thang 3". Cần full-text, có xếp hạng mức độ khớp, lọc thêm theo khoảng ngày và khoảng tiền.

Elasticsearch (ES) là công cụ tìm kiếm dựa trên Lucene, làm tốt đúng loại việc này.

### Khi nào KHÔNG dùng ES
- Lấy một đối tượng theo khóa: số tài khoản, `cifNo`, id lệnh chuyển. MySQL với index nhanh và chính xác hơn.
- Bất cứ thứ gì quyết định về tiền: số dư, kiểm hạn mức, idempotency. ES chỉ nhất quán sau vài giây và không có transaction.
- Báo cáo cần chính xác tuyệt đối, ví dụ đối soát cuối ngày. Làm trên MySQL hoặc kho dữ liệu riêng.
- Dữ liệu nhỏ và câu tìm đơn giản. Thêm ES lúc đó là thêm một hệ thống phải vận hành mà không được gì.

**Quy tắc: MySQL là nguồn sự thật. ES chỉ là bản sao phục vụ tìm kiếm, xóa đi dựng lại được bất cứ lúc nào.**

## 2. Khái niệm cốt lõi

### 2.1. Inverted index (chỉ mục đảo)
- Thay vì "tài liệu → các từ", ES lưu "từ → danh sách tài liệu chứa từ đó".
- Tìm "nguyen an" thì lấy danh sách của "nguyen" giao với danh sách của "an", rồi chấm điểm (BM25) theo độ hiếm của từ và độ dài trường.

### 2.2. Document, index, mapping
- **Document**: một bản ghi JSON, ví dụ một khách hàng.
- **Index**: tập document cùng loại. Tương tự bảng, nhưng không có join.
- **Mapping**: kiểu của từng trường. Phải khai báo rõ, không để ES tự đoán (dynamic mapping). Đoán sai thì muốn sửa phải tạo index mới.

| Kiểu | Được phân tích? | Dùng cho |
|---|---|---|
| `text` | Có, tách thành từ | Họ tên, nội dung chuyển khoản: tìm full-text |
| `keyword` | Không, giữ nguyên chuỗi | Số tài khoản, `cifNo`, trạng thái: lọc chính xác, sắp xếp, gom nhóm |
| `scaled_float` / `long` | | Số tiền. Tiền VND lưu dạng `long` theo đồng là đủ cho tìm kiếm. Con số chính xác lấy từ MySQL |
| `date` | | Thời gian. DB lưu micro giây epoch: chia 1.000 ra mili giây rồi index với `format: epoch_millis` |

Một trường có thể có cả hai: `full_name` là `text`, kèm trường con `full_name.raw` là `keyword` để sắp xếp.

### 2.3. Analyzer và tiếng Việt
- Analyzer = tokenizer (tách từ) + các bộ lọc token.
- Tiếng Việt có dấu: muốn gõ không dấu vẫn ra kết quả thì thêm bộ lọc **bỏ dấu**:
  - `asciifolding` có sẵn trong ES.
  - Hoặc `icu_folding`, cần plugin `analysis-icu`.
  - Phải kiểm bằng API `_analyze` rằng "Nguyễn Đình Ân" ra các token `nguyen`, `dinh`, `an`. Riêng chữ "đ" cần kiểm kỹ.
- Nên giữ hai cách phân tích cho cùng một trường: một bản giữ dấu, một bản bỏ dấu. Khớp có dấu thì được cộng điểm cao hơn.
- Tìm theo vài ký tự đầu (gõ đến đâu gợi ý đến đó): `edge_ngram` lúc index, hoặc kiểu `search_as_you_type`.
- Số điện thoại: lưu `keyword`, kèm một trường đảo ngược hoặc n-gram để tìm theo số cuối.

### 2.4. Shard, replica, near real-time
- **Shard**: index chia thành nhiều phần nằm trên nhiều node. Số primary shard chốt lúc tạo index; muốn đổi phải tạo index mới.
- **Replica**: bản sao của shard. Chịu lỗi khi node chết, và chia tải đọc.
- **Near real-time**: document ghi vào chỉ tìm thấy sau lần **refresh** (mặc định khoảng 1 giây). Nên chuyển tiền xong tìm ngay có thể chưa thấy. Chấp nhận được với tìm kiếm, không chấp nhận được với số dư.

### 2.5. Đồng bộ từ MySQL sang ES

| Cách | Mô tả | Đánh giá |
|---|---|---|
| Ghi kép trong service | Ghi MySQL rồi gọi ES | **Xấu**: lệch dữ liệu khi một bên lỗi (xem dual write ở [05](05-event-driven.md#23-vấn-đề-ghi-kép-dual-write)) |
| Sự kiện qua Outbox + Kafka | Consumer `search-indexer` nghe `TransferCompleted`, `CustomerUpdated` rồi ghi ES | **Tốt**: không mất, thử lại được. Cần consumer idempotent: dùng id nghiệp vụ làm `_id` của document |
| CDC (Debezium) | Đọc binlog MySQL, đẩy thay đổi sang Kafka, rồi sang ES | **Tốt**: không phải sửa code nghiệp vụ. Nhưng document là dòng của bảng, phải biến đổi thêm |
| Quét định kỳ theo `updated_at_epoch_us` | Job đọc các dòng mới sửa | Tạm được cho dữ liệu ít đổi. Không bắt được dòng bị xóa |

Dùng id nghiệp vụ làm `_id` thì ghi lặp chỉ là ghi đè: idempotent tự nhiên. Kèm số `version` lấy từ MySQL (`version_type: external`) để bản cũ tới muộn không đè bản mới.

### 2.6. Alias và reindex không gián đoạn
- Tên index thật có phiên bản: `minibank-customers-v1`, `minibank-statements-v1`.
- App chỉ dùng **alias** không có số: `minibank-customers`, `minibank-statements`.
- Đổi mapping hoặc analyzer:
  1. Tạo index `-v2` với mapping mới.
  2. Chạy `_reindex` từ `-v1`, hoặc dựng lại từ MySQL.
  3. Ghi song song vào cả hai trong thời gian chuyển.
  4. Chuyển alias sang `-v2` trong một lệnh nguyên tử.
  5. Xóa `-v1`.

### 2.7. Phân trang
- `from` + `size` sâu (trang 500) rất tốn: mỗi shard phải xếp hạng `from + size` kết quả. ES mặc định giới hạn 10.000 (`index.max_result_window`).
- Dùng `search_after` với một bộ sắp xếp ổn định (ví dụ `occurred_at` rồi `transfer_id`). Muốn kết quả không đổi giữa các trang thì kèm Point in Time (PIT).
- Cùng ý tưởng với phân trang theo con trỏ ở MySQL ([03](03-co-so-du-lieu.md)).

### 2.8. Spring Data Elasticsearch
- `@Document(indexName = "minibank-customers")` trỏ vào alias. `@Field(type = FieldType.Text, analyzer = "vi_folding")`.
- Repository cho các câu đơn giản. Câu phức tạp (bool query, cộng điểm cho trường) dùng `ElasticsearchOperations` hoặc Java API Client.
- Nên tự tạo index bằng file JSON mapping có phiên bản trong repo, không để Spring tự tạo index lúc khởi động.

### 2.9. ELK cho log khác ES cho nghiệp vụ

| | ES cho tìm kiếm nghiệp vụ | ELK / OpenSearch cho log |
|---|---|---|
| Dữ liệu | Khách hàng, giao dịch (bản sao từ MySQL) | Log ứng dụng, log truy cập |
| Luồng | Outbox/CDC → Kafka → consumer → ES | App ghi log JSON → Filebeat/Logstash → ES → Kibana |
| Người dùng | Khách, giao dịch viên qua API | Đội kỹ thuật qua Kibana |
| Giữ bao lâu | Theo vòng đời dữ liệu nghiệp vụ | Theo chính sách log (ILM: hot → warm → xóa) |
| Bảo mật | Theo quyền nghiệp vụ, che dữ liệu nhạy cảm | Log không được chứa dữ liệu nhạy cảm ngay từ đầu |

Nên tách cụm, hoặc ít nhất tách quyền truy cập. Không để người đọc log đọc được index khách hàng.

## 3. Áp dụng vào MiniBank

| Nhu cầu | Index (alias) | Trường chính | Nguồn đồng bộ | Giai đoạn |
|---|---|---|---|---|
| Giao dịch viên tìm khách hàng | `minibank-customers` → `-v1` | `cif_no` (keyword), `full_name` (text có dấu + không dấu + edge_ngram), `phone` (keyword + số cuối), `status` | Sự kiện `CustomerUpdated` | GĐ4 |
| Khách tìm giao dịch trong sao kê | `minibank-statements` → `-v1` | `account_id` (keyword), `occurred_at` (date), `amount` (long), `direction`, `description` (text bỏ dấu) | Sự kiện `TransferCompleted`, các bút toán nạp/rút | GĐ4 |
| Gom và tìm log | `logs-minibank-*` (ELK) | Log JSON có `requestId` hoặc `traceId` | Filebeat | GĐ3 |

Luật bảo mật cho ES nghiệp vụ:
- **Không** đưa CCCD đầy đủ vào ES (T13). Chỉ lưu 4 số cuối nếu thật sự cần tìm.
- Mọi câu tìm sao kê đều có bộ lọc bắt buộc `account_id` thuộc người đang đăng nhập. Lọc này đặt ở tầng service, không nhận từ client (T08).
- API sao kê F5 vẫn đọc từ MySQL. ES chỉ phục vụ API **tìm kiếm** riêng: `GET /api/v1/accounts/{number}/transactions/search?q=...`.

## 4. Cách làm từng bước (GĐ4)
1. Thêm `elasticsearch` (cùng `kibana` nếu cần xem) vào `compose.yaml`. Bật bảo mật, mật khẩu lấy từ `.env`.
2. Viết file mapping `src/main/resources/search/customers-v1.json` với analyzer `vi_folding` (tokenizer `standard` + `lowercase` + `asciifolding`). Kiểm bằng `_analyze` với vài tên có dấu, nhất là chữ "đ".
3. Job khởi tạo: tạo index `-v1` nếu chưa có, gắn alias.
4. Consumer `search-indexer` (group riêng) nghe sự kiện, ghi document với `_id` = id nghiệp vụ, kèm version external.
5. Job dựng lại toàn bộ từ MySQL (dùng khi đổi mapping hoặc khi lệch). Chạy theo lô, phân trang theo khóa chính.
6. API tìm kiếm: `bool` gồm `filter` (account_id, khoảng ngày, khoảng tiền) và `must` (`multi_match` trên trường có dấu và không dấu, trường có dấu được cộng điểm cao hơn). Phân trang bằng `search_after`.
7. Test với Testcontainers Elasticsearch:
   - Gõ không dấu vẫn tìm ra.
   - Không tìm thấy giao dịch của tài khoản khác.
   - Gửi trùng sự kiện không tạo document trùng.
8. Đo: thời gian từ lúc chuyển tiền đến lúc tìm thấy (độ trễ đồng bộ), và p95 của câu tìm.

## 5. Lỗi hay gặp và đánh đổi
- Coi ES là database chính, hoặc đọc số dư từ ES.
- Để dynamic mapping: số điện thoại thành `long` nên mất số 0 đầu, tên thành `text` không có bản `keyword`.
- Đổi mapping ngay trên index đang chạy (không được). Phải tạo index mới và chuyển alias.
- Phân trang `from` sâu.
- Quá nhiều shard nhỏ, tốn tài nguyên quản lý của cụm.
- Đưa dữ liệu nhạy cảm vào index vì "chỉ để tìm kiếm".
- Quên lọc theo chủ sở hữu, lộ giao dịch của người khác.
- Đánh đổi:
  - Thêm một cụm phải vận hành, sao lưu, nâng cấp, giám sát (JVM heap, dung lượng đĩa).
  - Dữ liệu trễ vài giây so với MySQL.
  - Đổi lại có tìm kiếm full-text, không dấu, xếp hạng, lọc nhiều chiều nhanh trên dữ liệu lớn.

## 6. Câu hỏi phỏng vấn
1. **Inverted index là gì?** Từ → danh sách tài liệu chứa từ đó. Nhờ vậy tìm full-text nhanh.
2. **`text` và `keyword` khác gì?** `text` được phân tích để tìm full-text. `keyword` giữ nguyên để lọc, sắp xếp, gom nhóm.
3. **Làm sao gõ không dấu vẫn tìm ra tên có dấu?** Analyzer có bộ lọc bỏ dấu (`asciifolding` / `icu_folding`), giữ thêm bản có dấu để cộng điểm.
4. **Đồng bộ MySQL sang ES thế nào cho không lệch?** Outbox hoặc CDC qua Kafka, consumer idempotent dùng id nghiệp vụ và version. Có job dựng lại toàn bộ.
5. **Vì sao chuyển tiền xong tìm ngay không thấy?** Near real-time: phải chờ refresh, mặc định khoảng 1 giây, cộng độ trễ của pipeline.
6. **Đổi analyzer khi đang chạy production?** Tạo index mới, reindex, chuyển alias nguyên tử.
7. **Phân trang sâu trong ES?** `search_after` (+ PIT), tránh `from` lớn.
8. **Khi nào không nên dùng ES?** Tra theo khóa, dữ liệu cần transaction hoặc chính xác tuyệt đối, dữ liệu nhỏ.

## 7. Đọc thêm
- Tài liệu Elasticsearch (mapping, text analysis, `search_after`, aliases, reindex, near real-time search): https://www.elastic.co/guide/index.html
- Spring Data Elasticsearch: https://docs.spring.io/spring-data/elasticsearch/reference/
- Debezium: https://debezium.io/documentation/
- OpenSearch (bản mã nguồn mở rẽ nhánh, hay dùng cho log): https://opensearch.org/docs/latest/
- Martin Kleppmann, *Designing Data-Intensive Applications*: chương về storage và index, và phần "derived data".
