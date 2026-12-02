# MiniBank: Mục tiêu, kết quả và lộ trình

Trạng thái: đã chốt hướng đi (02/12/2026). Đây là tài liệu sống, cập nhật khi có thay đổi.

## 1. Mục đích

**Học Java backend qua thực chiến, để xin được việc backend remote.** Ưu tiên các công ty ngân hàng và fintech, hoặc công ty nước ngoài có khách hàng tài chính.

Cách học: dựng một ngân hàng giả lập tên MiniBank rồi làm lớn dần qua từng giai đoạn. Mỗi kiến thức đều gắn với một tình huống nghiệp vụ có thật, mỗi tình huống có test kiểm chứng.

### Không phải mục đích
- Không xây một ngân hàng thật hay một sản phẩm để bán.
- Không làm giao diện. Chỉ dùng Swagger UI và Postman/Bruno để gọi API.
- Không đạt chuẩn vận hành ngân hàng thật. Chỉ cần đúng tư duy và đúng kỹ thuật để giải thích được khi phỏng vấn.

## 2. Kết quả cuối cùng

| # | Sản phẩm | Dùng để làm gì |
|---|---|---|
| 1 | Repo GitHub `minibank` công khai, README tiếng Anh, có sơ đồ kiến trúc, chạy được bằng 1 lệnh `docker compose up` | Đưa vào CV, gửi kèm khi ứng tuyển |
| 2 | Báo cáo hiệu năng: đo trước/sau khi tối ưu, có số liệu | Trả lời vòng "nhận repo, tối ưu, viết report" |
| 3 | Báo cáo bảo mật: rủi ro, cách đã xử lý, phần chưa làm | Trả lời câu hỏi bảo mật, gây ấn tượng với ngân hàng |
| 4 | Sổ quyết định thiết kế (ADR): mỗi quyết định ghi chọn gì, vì sao, đánh đổi gì | Trả lời câu "tại sao anh làm vậy" |
| 5 | Bộ câu trả lời phỏng vấn, viết theo lời của anh | Ôn tập trước khi phỏng vấn |
| 6 | Video demo 5-10 phút bằng tiếng Anh | Luyện và chứng minh khả năng tiếng Anh cho việc remote |
| 7 | CV mới: Java/Spring backend, có phần nghiệp vụ ngân hàng | Đi ứng tuyển |

## 3. Nhịp học

- Khoảng 10-12 giờ/tuần cho Java, 1 giờ/ngày cho tiếng Anh. Không gấp, chậm hơn cũng được.
- Mỗi bài tập là một tình huống nghiệp vụ, có test đỏ viết sẵn. Anh tự code cho đến khi test xanh, sau đó ghi 3-5 dòng quyết định thiết kế.
- Em dựng hạ tầng và một module mẫu. Phần nghiệp vụ anh tự viết.
- Cuối mỗi giai đoạn có **checkpoint**. Phải qua phỏng vấn giả lập mới sang giai đoạn sau.

## 4. Lộ trình và checkpoint

Không đặt hạn thời gian. Đạt checkpoint của giai đoạn nào thì sang giai đoạn sau.

### GĐ1: Java thuần, chưa dùng Spring (ngắn, chỉ học phần nền)
Viết phần lõi của ngân hàng bằng Java thuần, lưu dữ liệu trong bộ nhớ, chạy bằng dòng lệnh.
- OOP: Customer, Account, Transaction. Interface `AccountRepository` có bản lưu trong bộ nhớ. Sang GĐ2 sẽ thay bằng database mà không phải sửa logic nghiệp vụ, đó là bài học thực tế về giá trị của interface.
- Tiền tệ dùng `BigDecimal`. Học vì sao không được dùng `double`.
- Collections, Generics, Stream, Optional, Record, Exception tự định nghĩa (ví dụ số dư không đủ).
- Heap/Stack, String pool, tham chiếu, `equals`/`hashCode`.
- Đồng thời ở mức cơ bản: 2 luồng cùng chuyển tiền, gặp race condition, sửa bằng `synchronized`, rồi gặp deadlock và sửa bằng cách khóa theo thứ tự.
- Stack, Queue, Linked list: tự cài đặt và dùng vào một tình huống, ví dụ hàng đợi lệnh chuyển tiền.
- Test bằng JUnit 5.

**Checkpoint GĐ1, đạt khi:**
- [ ] Mở tài khoản, nạp tiền, rút tiền, chuyển tiền chạy đúng. Tất cả test xanh.
- [ ] Test chạy 1.000 lệnh chuyển đồng thời mà tổng tiền toàn hệ thống không đổi.
- [ ] Giải thích được: heap/stack, String pool, vì sao `BigDecimal`, `equals`/`hashCode`, 4 tính chất OOP chỉ thẳng vào code của chính mình.

**Phỏng vấn giả lập GĐ1** (30 phút, tiếng Việt): 8 câu lý thuyết Java core, 1 bài sửa code trực tiếp (em đưa một đoạn có lỗi race condition hoặc lỗi so sánh `==`), 1 câu "nếu là anh thì thiết kế lớp Account thế nào".

### GĐ2: Spring Boot + Database + bảo mật cơ bản
Đưa phần lõi GĐ1 lên Spring Boot thành REST API, lưu Postgres. Có thêm bài làm với Oracle.
- REST API, validate, xử lý lỗi tập trung, Swagger.
- JPA/Hibernate, N+1, index, phân trang, Flyway.
- `@Transactional`, isolation level, khóa lạc quan/bi quan.
- Bút toán kép (sổ cái), idempotency key.
- Spring Security + tự làm JWT để hiểu bản chất, phân quyền khách hàng / giao dịch viên. Sau đó chuyển sang Keycloak ở GĐ5.
- Test với JUnit, Mockito, Testcontainers.

**Checkpoint GĐ2, đạt khi:**
- [ ] Các module `customer`, `account`, `ledger`, `transfer` chạy qua API, có Swagger.
- [ ] Test chứng minh được 4 điều: chuyển tiền lỗi giữa chừng thì không mất tiền; 100 lệnh song song thì số dư không âm; bấm 2 lần thì chỉ trừ 1 lần; khách A không xem được tài khoản của khách B.
- [ ] Sao kê 10.000 giao dịch trả về dưới 200ms, và có ghi lại số liệu trước/sau khi tối ưu.

**Phỏng vấn giả lập GĐ2** (45 phút): 10 câu về Spring/JPA/transaction, 1 bài làm module nhỏ (ví dụ thêm phí chuyển tiền), 1 bài đọc code để tìm lỗi N+1.


### GĐ3: Đồng thời, cache, vận hành
- Race condition, volatile, thread pool, CompletableFuture.
- Redis: cache biểu phí và tỷ giá, khóa phân tán, giới hạn tần suất gọi API.
- Docker Compose cho cả hệ thống, ELK để gom log, load test bằng k6.

**Checkpoint GĐ3, đạt khi:**
- [ ] Toàn hệ thống chạy được bằng `docker compose up`.
- [ ] Có báo cáo hiệu năng số 1: tải trước/sau, nút thắt nằm ở đâu, đã sửa thế nào.

**Phỏng vấn giả lập GĐ3:** câu hỏi về đồng thời và cache, thêm **1 phần trình bày bằng tiếng Anh 5 phút**.

### GĐ4: Hệ thống phân tán
- Tách service, API Gateway / load balancer.
- Kafka từ cơ bản đến nâng cao: ACK, hot partition, DLQ.
- Saga và Outbox cho chuyển tiền liên ngân hàng (có một service giả lập Napas).
- Tiết kiệm có kỳ hạn: Spring Batch tính lãi cuối ngày, đối soát cuối ngày.
- gRPC, mở rộng database (tách đọc/ghi), K8s cơ bản.

**Checkpoint GĐ4, đạt khi:**
- [ ] Chuyển tiền liên ngân hàng qua Kafka. Khi Napas giả lập lỗi thì Saga hoàn tiền đúng.
- [ ] Batch đối soát cuối ngày phát hiện được chênh lệch do anh cố ý tạo ra.
- [ ] Có sơ đồ kiến trúc và ADR cho từng quyết định tách service.

**Phỏng vấn giả lập GĐ4:** thiết kế hệ thống (vẽ kiến trúc chuyển tiền liên ngân hàng) và câu hỏi về Kafka/Saga. Một nửa bằng tiếng Anh.

### GĐ5: Bảo mật chuyên sâu
- Keycloak/OAuth2, OTP cho giao dịch, maker-checker (một người lập lệnh, người khác duyệt).
- OWASP Top 10 và IDOR, mTLS, ký HMAC chống gửi lại request, mã hóa và che dữ liệu nhạy cảm, Vault, audit log, quét lỗ hổng thư viện.
- Đọc lướt Thông tư 09/2020/TT-NHNN và Thông tư 50/2024/TT-NHNN.

**Checkpoint GĐ5, đạt khi:**
- [ ] Có báo cáo bảo mật. Mỗi rủi ro được xử lý đều có test chứng minh.
- [ ] Bắt đầu nộp CV thử để xem thị trường phản hồi.

**Phỏng vấn giả lập GĐ5:** em đưa một đoạn API có lỗ hổng, anh tìm và sửa. Thêm câu hỏi về token, mã hóa, quy định của NHNN.

### GĐ6: Hoàn thiện và luyện phỏng vấn
- Làm lại README tiếng Anh, quay video demo, viết lại CV.
- Bài "repo lạ": lấy một project Spring mã nguồn mở, viết báo cáo tối ưu và bảo mật.
- Tự trả lời lại toàn bộ danh sách câu hỏi từ video ban đầu.
- Một ít LeetCode easy/medium.

**Checkpoint GĐ6, đạt khi:**
- [ ] Đủ 7 sản phẩm ở mục 2.
- [ ] Qua phỏng vấn giả lập tổng hợp **hoàn toàn bằng tiếng Anh**, 60 phút.

## 5. Cách chấm phỏng vấn giả lập

Em đóng vai người phỏng vấn, mỗi lần một phiên riêng. Chấm theo 4 tiêu chí:

| Tiêu chí | Điểm |
|---|---|
| Hiểu đúng lý thuyết | 0-3 |
| Giải thích bằng chính code của mình | 0-3 |
| Làm được bài trực tiếp | 0-3 |
| Nêu được đánh đổi khi chọn giải pháp | 0-1 |

Đạt từ 7/10 trở lên thì qua giai đoạn. Chưa đạt thì em chỉ ra phần yếu, anh ôn lại 1 tuần rồi phỏng vấn lại.
