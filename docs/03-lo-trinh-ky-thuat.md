# 03. Lộ trình kỹ thuật đầy đủ

Trạng thái: đề xuất (16/12/2026). Tài liệu sống.

[00. Mục tiêu và lộ trình](00-muc-tieu-va-lo-trinh.md) nói **vì sao** và **checkpoint**. Tài liệu này là **bản đồ kiến thức**: mọi chủ đề một backend Java hướng ngân hàng cần biết, học ở giai đoạn nào, làm ở chức năng nào của MiniBank, đọc tài liệu nào, tham khảo khóa học nào.

Cách đọc mỗi dòng: **chủ đề → làm ở đâu trong MiniBank → tài liệu nội bộ → nguồn ngoài**. Không học chủ đề nào mà không có chỗ dùng trong dự án.

## 1. Nguyên tắc

1. **Cơ bản trước, rộng sau.** GĐ2 (F0-F8) phải chắc rồi mới sang Kafka, Elasticsearch, K8s. Biết dùng Kafka mà không giải thích được transaction thì phỏng vấn vẫn trượt.
2. **Mỗi chủ đề có bằng chứng:** một test, một số đo, hoặc một ADR trong repo.
3. **Học xen kẽ Java core** theo [ADR-0004](adr/0004-vao-spring-som.md).
4. **Khóa học là bản đồ, không phải đích.** Xem khóa để biết có những gì, rồi làm trong MiniBank. Xem hết khóa mà không làm thì gần như không đọng lại.

## 2. Bản đồ theo giai đoạn

### GĐ1-GĐ2. Nền tảng (đang làm: F0-F8)

| Chủ đề | Làm ở đâu | Tài liệu nội bộ |
|---|---|---|
| Java core: OOP, exception, collections, generics, stream, record, `equals`/`hashCode` | Bài 3-6, entity và DTO trong F1-F3 | [Giáo án GĐ1](giao-an/gd1-java-thuan.md) |
| JVM: heap/stack, GC cơ bản, String pool | Bài 3 | Giáo án GĐ1 |
| Đa luồng: thread, `synchronized`, `ExecutorService`, race condition, deadlock | Bài 7, test 100 luồng trong F4 | Giáo án GĐ1, [thiết kế 03 mục 5](thiet-ke/03-co-so-du-lieu.md#5-khóa) |
| Spring core: IoC/DI, bean, proxy, AOP, auto-configuration, profile, `@ConfigurationProperties` | Toàn bộ `spring-api/` | [Thiết kế 02](thiet-ke/02-tang-middleware.md) |
| REST: thiết kế đường dẫn, mã trả về, validate, ProblemDetail, phân trang, phiên bản | F1-F5 | [Quy ước 03](quy-uoc/03-thiet-ke-api.md) |
| Middleware: filter, interceptor, xử lý lỗi tập trung, mã truy vết | Đã có, mở rộng ở F6 | [Thiết kế 02](thiet-ke/02-tang-middleware.md) |
| SQL và MySQL: JOIN, GROUP BY, subquery, kiểu dữ liệu, ràng buộc | F1-F3, câu đối soát | [Quy ước 02](quy-uoc/02-co-so-du-lieu.md) |
| Transaction, isolation, khóa, deadlock | F3, F4 | [Thiết kế 03](thiet-ke/03-co-so-du-lieu.md) |
| JPA/Hibernate: entity, quan hệ, lazy/eager, dirty checking, N+1, `@Version` | F2-F5 | Thiết kế 03 |
| Index, `EXPLAIN`, phân trang con trỏ, đo hiệu năng | F5 | Thiết kế 03 mục 6, 8 |
| Flyway, migration không gián đoạn | F0 trở đi | Quy ước 02 mục 7 |
| Redis: rate limit, idempotency, OTP, cache | F0, F4, F7, F8 | [Thiết kế 04](thiet-ke/04-redis-va-cache.md) |
| Spring Security, JWT, phân quyền, IDOR | F6 | [Thiết kế 07](thiet-ke/07-bao-mat.md) |
| Test: JUnit 5, AssertJ, Mockito, MockMvc, Testcontainers | Mọi chức năng | [Quy ước 05](quy-uoc/05-viet-test.md) |
| Git, commit, tự review | Mọi chức năng | [Quy ước 04](quy-uoc/04-git-va-commit.md) |
| Postman: collection, biến, test script, Runner | Mọi chức năng | `spring-api/postman/` |

### GĐ3. Đồng thời nâng cao, cache, vận hành

| Chủ đề | Làm ở đâu | Tài liệu nội bộ |
|---|---|---|
| `CompletableFuture`, thread pool, virtual thread (Java 21) | Gọi song song nhiều nguồn khi dựng sao kê | Thiết kế 03 |
| Khóa phân tán, cache stampede | Batch chạy nhiều bản, cache biểu phí | Thiết kế 04 |
| Docker: image nhiều tầng, chạy không phải root | Đóng gói `spring-api` | [Thiết kế 08](thiet-ke/08-quan-sat-va-van-hanh.md) |
| Docker Compose cả hệ thống | `docker compose up` một lệnh | Thiết kế 08 |
| CI: GitHub Actions chạy `./mvnw verify` | Mỗi lần push | Thiết kế 08 |
| Log JSON, metric (Micrometer, Prometheus, Grafana) | Bảng theo dõi số 429, p95, bể kết nối | Thiết kế 08 |
| Load test bằng k6, báo cáo hiệu năng số 1 | Chuyển tiền, sao kê | Thiết kế 08 |
| Resilience: timeout, retry có giãn cách, circuit breaker (Resilience4j) | Gọi dịch vụ SMS giả lập | Thiết kế 08 |

### GĐ4. Hệ thống phân tán

| Chủ đề | Làm ở đâu | Tài liệu nội bộ |
|---|---|---|
| Sự kiện nội bộ, `@TransactionalEventListener` | Báo biến động số dư (bản đầu) | [Thiết kế 05](thiet-ke/05-event-driven.md) |
| Transactional Outbox | `transfer` phát `TransferCompleted` | Thiết kế 05 |
| Kafka: topic, partition, key, consumer group, offset, acks, DLQ | notification, audit, search-indexer | Thiết kế 05 |
| Consumer idempotent (T11) | `processed_events` | Thiết kế 05 |
| Saga, bù trừ (T10) | Chuyển liên ngân hàng qua Napas giả lập | Thiết kế 05 |
| Elasticsearch: mapping, analyzer tiếng Việt, alias, đồng bộ qua sự kiện | Tìm khách, tìm giao dịch theo nội dung | [Thiết kế 06](thiet-ke/06-elasticsearch-va-tim-kiem.md) |
| ELK hoặc OpenSearch cho log | Gom log mọi service | Thiết kế 06, 08 |
| Trace phân tán (OpenTelemetry) | Theo một lệnh chuyển qua 3 service | Thiết kế 08 |
| API Gateway, service discovery, cấu hình tập trung | Spring Cloud Gateway trước các service | [Thiết kế 01](thiet-ke/01-kien-truc-tong-the.md) |
| Spring Batch | Tính lãi tiết kiệm (T12), đối soát cuối ngày (T06) | Thiết kế 03 mục 8 |
| Read replica, partition | Sao kê nhiều năm | Thiết kế 03 mục 8 |
| gRPC (biết để so sánh với REST) | Gọi nội bộ core ↔ interbank | |
| Kubernetes cơ bản: Deployment, Service, probe, ConfigMap, Secret | Chạy MiniBank trên minikube | Thiết kế 08 |

### GĐ5. Bảo mật chuyên sâu

| Chủ đề | Làm ở đâu | Tài liệu nội bộ |
|---|---|---|
| OAuth2/OpenID Connect, Keycloak | Thay JWT tự làm ở F6 | [Thiết kế 07](thiet-ke/07-bao-mat.md) |
| OWASP API Security Top 10, ASVS | Báo cáo bảo mật | Thiết kế 07 |
| HMAC + timestamp + nonce (T14), mTLS | API cho đối tác | Thiết kế 07 |
| Mã hóa cột nhạy cảm, che dữ liệu (T13) | CCCD, số điện thoại | Thiết kế 07 |
| Vault, xoay vòng bí mật | Mật khẩu DB, khóa JWT | Thiết kế 07 |
| Audit log không sửa được | `audit-service` | Thiết kế 05, 07 |
| Quét thư viện (Dependabot, OWASP Dependency-Check), quét image | CI | Thiết kế 07, 08 |
| Quy định NHNN: Thông tư 09/2020, 50/2024 (đọc lướt) | Mục "tuân thủ" trong báo cáo bảo mật | |

### GĐ6. Hoàn thiện, thiết kế hệ thống, phỏng vấn

| Chủ đề | Làm ở đâu |
|---|---|
| System design: ước lượng, cân bằng tải, cache, sharding, nhất quán, CAP | Luyện vẽ lại kiến trúc MiniBank và 5 đề kinh điển (rate limiter, URL shortener, ví điện tử, thông báo, tìm kiếm) |
| Cấu trúc dữ liệu và giải thuật | LeetCode easy/medium, khoảng 100 bài theo chủ đề |
| Tiếng Anh kỹ thuật | README tiếng Anh, video demo, phỏng vấn giả lập bằng tiếng Anh |
| Cloud cơ bản (AWS): EC2, RDS, ElastiCache, S3, IAM | Triển khai thử MiniBank một lần, ghi chi phí |

## 3. Nguồn tham khảo: khóa học, sách, tài liệu

Chọn ít nguồn mà chắc. Mỗi chủ đề chỉ cần 1 nguồn chính, còn lại để tra cứu.

### Lộ trình tổng quát (để đối chiếu, không cần học hết)

| Nguồn | Dùng để |
|---|---|
| roadmap.sh: Backend, Java, Spring Boot, System Design (https://roadmap.sh) | Đối chiếu xem còn thiếu mảng nào |
| Spring Academy (https://spring.academy) | Khóa chính thức của nhóm Spring: Spring Boot, Spring Security, Spring Data |
| Baeldung (https://www.baeldung.com) | Tra cứu cách làm từng việc nhỏ trong Spring |

### Theo chủ đề

| Chủ đề | Nguồn chính | Ghi chú |
|---|---|---|
| Java core | *Effective Java* bản 3, Joshua Bloch | Đọc theo mục khi gặp, không đọc một mạch |
| Đa luồng | *Java Concurrency in Practice*, Brian Goetz | Chương 1-5 là đủ cho phỏng vấn |
| Spring | Tài liệu chính thức Spring Framework và Spring Boot | Phần Core (IoC, AOP), Web MVC, Data Access |
| JPA, SQL, MySQL | *High-Performance Java Persistence*, Vlad Mihalcea; *Use The Index, Luke!*, Markus Winand | Hai nguồn tốt nhất cho tầng dữ liệu |
| MySQL vận hành | *High Performance MySQL* bản 4; MySQL 8.4 Reference Manual (InnoDB) | |
| Redis | Tài liệu chính thức Redis; Redis University (trên trang redis.io) | Khóa miễn phí của chính Redis |
| Kafka, sự kiện | Confluent Developer (https://developer.confluent.io), khóa Kafka 101 và Event Sourcing; microservices.io của Chris Richardson | Outbox, Saga có mẫu rõ ràng ở microservices.io |
| Microservices | *Microservices Patterns*, Chris Richardson; *Building Microservices*, Sam Newman | |
| Elasticsearch | Tài liệu chính thức Elastic và các khóa miễn phí trên trang Elastic | |
| Bảo mật | OWASP Top 10, OWASP API Security Top 10, OWASP ASVS, OWASP Cheat Sheet Series | Cheat Sheet là tài liệu dễ áp dụng nhất |
| Hệ thống dữ liệu | *Designing Data-Intensive Applications*, Martin Kleppmann | Sách nền quan trọng nhất cho GĐ4 |
| System design | *System Design Interview* tập 1-2, Alex Xu (ByteByteGo) | Luyện phỏng vấn |
| Docker, K8s | Tài liệu chính thức Docker, Kubernetes (phần Tutorials) | |
| Quan sát | Tài liệu Micrometer, OpenTelemetry, Grafana | |
| Load test | Tài liệu k6 (https://grafana.com/docs/k6) | |

### Repo mẫu để đọc code

| Repo | Đọc để học |
|---|---|
| spring-projects/spring-petclinic | Cách nhóm Spring tổ chức một app nhỏ |
| spring-petclinic/spring-petclinic-rest | Chia theo tầng, so với cách chia theo module của MiniBank |
| sivaprasadreddy/spring-modular-monolith | Modular monolith với Spring Modulith, gần MiniBank nhất |
| eventuate-tram (Chris Richardson) | Outbox, Saga cài đặt thật |

## 4. Thứ tự làm ngay

1. **F0** (xong 16/12/2026): MySQL, Redis, Testcontainers, rate limit dùng chung, Postman.
2. Đọc [thiết kế 01-03](thiet-ke/README.md) và [quy ước](quy-uoc/README.md), khoảng 2-3 buổi.
3. **F1 Khách hàng** kèm Bài 4 Exception: chức năng đầu tiên tự viết theo quy ước.
4. **F2, F3**: đây là lúc transaction và bút toán kép thành kỹ năng thật.
5. **F4**: phần khó nhất và đáng kể nhất trong phỏng vấn. Làm chậm, test kỹ.
6. **F5-F8**, sau đó phỏng vấn giả lập GĐ2.

Mỗi chức năng xong: test xanh, Postman chạy đúng, đánh dấu trong [tiến độ](tien-do.md), ghi 3-5 dòng "đã học được gì" vào nhật ký.
