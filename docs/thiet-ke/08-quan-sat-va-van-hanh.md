# 08. Quan sát và vận hành

Trạng thái: một phần đã có từ khung và F0 (mã request, health). Phần chính làm ở GĐ3. Tài liệu sống, là đầu vào cho báo cáo hiệu năng số 1.

Liên quan: [tầng middleware](02-tang-middleware.md), [Redis](04-redis-va-cache.md), [Elasticsearch và ELK](06-elasticsearch-va-tim-kiem.md), [bảo mật](07-bao-mat.md), [lộ trình GĐ3](../00-muc-tieu-va-lo-trinh.md).

## 1. Vì sao cần

Code chạy đúng trên máy mình chưa phải là xong. Khi chạy thật cần trả lời được:
- Khách báo "chuyển tiền lỗi lúc 9 giờ 15": request đó đã đi qua những đâu, lỗi ở bước nào?
- Hệ thống có đang chậm không? Chậm ở API nào, chậm từ lúc nào?
- Một bản app vừa chết: load balancer có biết để ngừng gửi request vào không?
- Deploy bản mới có làm rơi request đang chạy không?
- Chịu được bao nhiêu lệnh chuyển mỗi giây trước khi chậm?

Người phỏng vấn cho vị trí backend ngân hàng hay hỏi kiểu: "production chậm, anh làm gì đầu tiên?"

## 2. Khái niệm cốt lõi

### 2.1. Ba trụ cột

| Trụ | Trả lời câu hỏi | Công cụ ở MiniBank |
|---|---|---|
| **Log** | Chuyện gì đã xảy ra với **một** request cụ thể | SLF4J + Logback, log JSON, ELK (GĐ3) |
| **Metric** | Hệ thống **nói chung** đang thế nào, xu hướng ra sao | Micrometer → Prometheus → Grafana |
| **Trace** | Một request đi qua **những service nào**, mỗi chặng tốn bao lâu | Micrometer Tracing / OpenTelemetry → Tempo, Jaeger hoặc Zipkin |

### 2.2. Log
- **Đã có**: `RequestIdFilter` gắn `X-Request-Id` vào MDC, mọi dòng log có `[requestId]`. `AccessLogInterceptor` ghi `POST /api/v1/accounts/{number}/deposits -> 200 (458 ms)`.
- **Log có cấu trúc (JSON)**: máy đọc được, lọc được theo trường (`requestId`, `userId`, `status`). Spring Boot hỗ trợ sẵn qua `logging.structured.format.console` (ECS, Logstash, GELF).
- **Mức log**:
  - `ERROR`: cần người xử lý.
  - `WARN`: bất thường nhưng hệ thống tự chịu được, ví dụ Redis chết nên rate limit cho qua.
  - `INFO`: mốc nghiệp vụ, ví dụ lệnh chuyển hoàn tất.
  - `DEBUG`: chỉ bật khi điều tra.
- **Không log dữ liệu nhạy cảm** ([07](07-bao-mat.md#48-che-dữ-liệu-trong-log-t13)): mật khẩu, token, OTP, CCCD đầy đủ.
- Ghi log ra stdout, để hạ tầng (Docker, Filebeat) gom về. Không tự ghi file trong container.

### 2.3. Metric
- Spring Boot Actuator + Micrometer tự sinh metric cho HTTP, JVM, Hikari, Redis (Lettuce). Thêm `micrometer-registry-prometheus` và mở endpoint `/actuator/prometheus` (chỉ trong mạng nội bộ).
- **RED** cho mỗi API: **R**ate (số request/giây), **E**rrors (tỉ lệ lỗi), **D**uration (thời gian phản hồi).
- **USE** cho mỗi tài nguyên: **U**tilization (mức dùng), **S**aturation (hàng chờ), **E**rrors. Ví dụ với bể kết nối Hikari: số kết nối đang dùng, số luồng đang chờ kết nối, số lần chờ quá hạn.
- **Phân vị**: nhìn p95/p99, không nhìn trung bình. Trung bình 50 ms có thể che 1% request mất 5 giây, và 1% đó là hàng nghìn khách.
- Metric riêng của MiniBank:

| Metric | Loại | Ý nghĩa |
|---|---|---|
| `minibank.ratelimit.rejected` (tag `level=read/write`) | Counter | Số request bị 429. Tăng vọt là đang bị spam hoặc giới hạn quá chặt |
| `minibank.ratelimit.fail_open` | Counter | Số lần cho qua vì Redis lỗi. Khác 0 là phải cảnh báo |
| `minibank.transfer.completed` (tag `result`) | Counter | Lệnh chuyển thành công hay bị từ chối theo lý do |
| `minibank.transfer.amount` | Distribution summary | Phân bố số tiền chuyển |
| `minibank.outbox.pending` | Gauge | Số sự kiện chưa gửi (GĐ4) |
| Consumer lag Kafka | Gauge | Bên nghe đang chậm bao xa (GĐ4) |

- Tag phải có **ít giá trị**: không gắn `userId` hay `accountNumber` vào tag, vì mỗi giá trị là một chuỗi metric riêng và Prometheus sẽ phình to.

### 2.4. Trace
- Một trace gồm nhiều span. Mỗi span là một chặng: HTTP vào, câu SQL, gọi Redis, gửi Kafka, gọi service khác.
- `traceId` được truyền qua header `traceparent` (chuẩn W3C Trace Context) giữa các service, và qua header của message Kafka.
- Khi có nhiều service (GĐ4), `traceId` thay vai trò của `X-Request-Id`. Có thể giữ `X-Request-Id` cho client, ghi kèm cả hai trong log.
- Spring Boot: `micrometer-tracing-bridge-otel` + exporter OTLP. Log tự có `traceId`, `spanId` trong MDC.
- Lấy mẫu (sampling): production thường chỉ lưu một phần trace. Lỗi thì luôn lưu.

### 2.5. Health: liveness và readiness
- **Liveness**: tiến trình còn sống không. Sai thì **khởi động lại** container.
- **Readiness**: có sẵn sàng nhận request không. Sai thì **ngừng gửi** request vào, nhưng không khởi động lại.
- Phát hiện khi chạy thật ngày 16/12/2026:
  - Dừng Redis thì `/actuator/health` (tổng) trả **503** vì có thành phần `redis: DOWN`.
  - `/actuator/health/readiness` vẫn **200**.
  - Nếu load balancer kiểm `/actuator/health` thì chỉ vì Redis chết mà **mọi** bản app bị rút khỏi vòng phục vụ, toàn hệ thống ngừng. Điều này ngược với chủ trương fail-open của rate limit ([ADR-0006](../adr/0006-rate-limit-redis-fail-open.md)).
- Quy tắc:
  - Load balancer và readiness probe của K8s kiểm `/actuator/health/readiness`.
  - Liveness probe kiểm `/actuator/health/liveness`.
  - Chỉ thêm vào nhóm readiness những thứ mà thiếu thì app **thật sự** không phục vụ được, ví dụ MySQL (`management.endpoint.health.group.readiness.include=readinessState,db`).
  - Không đưa Redis vào nhóm liveness.
  - `/actuator/health` tổng dùng cho bảng giám sát và cảnh báo.

### 2.6. Cấu hình theo môi trường (12-factor)
- Cùng một bản build chạy ở mọi môi trường. Khác nhau chỉ ở cấu hình đưa vào bằng biến môi trường.
- MiniBank đã làm: `application.yml` dùng `${MYSQL_PASSWORD}`, `${REDIS_PORT:6380}`. Máy cá nhân đọc từ `.env`.
- Profile Spring (`local`, `test`, `prod`) chỉ dùng cho khác biệt thật về hành vi, ví dụ tắt Swagger trên prod. Không dùng profile để chứa mật khẩu.

### 2.7. Docker image
- **Multi-stage build**: stage 1 dùng JDK và Maven để build, stage 2 chỉ dùng JRE và file jar. Image nhỏ hơn, ít lỗ hổng hơn.
- Hoặc dùng `./mvnw spring-boot:build-image` (Cloud Native Buildpacks), không cần viết Dockerfile.
- **Chạy bằng user không phải root** (`USER app`).
- Tách lớp jar (layered jar) để thư viện ít đổi được cache, build lại nhanh.
- Không đưa `.env` hay bí mật vào image. Kiểm bằng `docker history`.
- Đặt giới hạn bộ nhớ cho container. JVM hiện đại tự đọc giới hạn này; chỉnh thêm bằng `-XX:MaxRAMPercentage`.

### 2.8. Tắt êm (graceful shutdown)
- `server.shutdown=graceful` (mặc định trong Spring Boot 3.4 trở đi) cùng `spring.lifecycle.timeout-per-shutdown-phase=30s`.
- Khi nhận SIGTERM:
  1. Readiness chuyển sang từ chối, để load balancer ngừng gửi request mới.
  2. Chờ request đang chạy xong.
  3. Đóng kết nối DB, Redis, Kafka.
- Lệnh chuyển tiền đang chạy dở không bị cắt ngang. Nếu bị cắt, transaction rollback và idempotency key cho phép khách gửi lại an toàn.

### 2.9. Timeout ở mọi lời gọi ra ngoài
Không có timeout thì một phụ thuộc chậm sẽ giữ luồng, và hết luồng là cả app treo.

| Gọi tới | Cấu hình | Giá trị MiniBank |
|---|---|---|
| MySQL, chờ lấy kết nối từ bể | `spring.datasource.hikari.connection-timeout` | 3 giây |
| MySQL, câu lệnh chạy | `jakarta.persistence.query.timeout` hoặc timeout của transaction | Đặt khi làm F4, F5 |
| Redis | `spring.data.redis.timeout`, `connect-timeout` | 200 ms, 500 ms |
| HTTP tới đối tác (Napas giả lập) | Timeout của `RestClient` / `HttpClient` | GĐ4. Thêm circuit breaker (Resilience4j) |
| Kafka producer | `delivery.timeout.ms`, `request.timeout.ms` | GĐ4 |

### 2.10. Sao lưu và khôi phục MySQL
- Bản logic: `mysqldump --single-transaction --routines --triggers minibank`. `--single-transaction` cho bản chụp nhất quán với InnoDB mà không khóa bảng.
- Bản vật lý hoặc gia tăng cho dữ liệu lớn: Percona XtraBackup, MySQL Enterprise Backup, hoặc snapshot của dịch vụ cloud.
- Khôi phục về một thời điểm (PITR) cần bản sao lưu đầy đủ cộng với binlog.
- **Backup chưa từng thử khôi phục thì coi như không có backup.** Nên có bài tập: xóa database, khôi phục, kiểm tổng Nợ = tổng Có.
- File backup chứa dữ liệu nhạy cảm: mã hóa và giới hạn quyền truy cập ([07](07-bao-mat.md)).

### 2.11. Load test bằng k6
- Viết kịch bản bằng JavaScript:
  1. Đăng nhập.
  2. Xem số dư.
  3. Chuyển tiền với `Idempotency-Key` ngẫu nhiên.
- Các kiểu tải:
  - **Smoke**: vài người dùng, kiểm kịch bản chạy đúng.
  - **Load**: mức tải mong đợi.
  - **Stress**: tăng dần tới khi hỏng, để biết giới hạn.
  - **Soak**: chạy lâu để tìm rò rỉ bộ nhớ hoặc kết nối.
- Đặt ngưỡng (`thresholds`) cho p95 và tỉ lệ lỗi. Ngưỡng cụ thể chốt khi đo lần đầu, ghi vào báo cáo hiệu năng.
- Khi chạy load test thì tắt hoặc nới rate limit, nếu không chỉ đo được lỗi 429.
- Vừa chạy vừa xem Grafana: p95 tăng lúc nào, Hikari có bị cạn kết nối không, CPU MySQL ra sao.

### 2.12. Thread dump và heap dump (cơ bản)
- **Thread dump** (`jcmd <pid> Thread.print`, `jstack`, hoặc `/actuator/threaddump` nếu mở trong mạng nội bộ): xem các luồng đang làm gì. Nhiều luồng cùng chờ `HikariPool.getConnection` nghĩa là bể kết nối cạn. Luồng `BLOCKED` chờ nhau là dấu hiệu deadlock trong Java.
- **Heap dump** (`jcmd <pid> GC.heap_dump file.hprof`, mở bằng Eclipse MAT): tìm đối tượng chiếm bộ nhớ khi có `OutOfMemoryError`. Bật `-XX:+HeapDumpOnOutOfMemoryError`.
- Heap dump chứa dữ liệu trong bộ nhớ, kể cả dữ liệu khách hàng: xử lý như dữ liệu nhạy cảm.
- **Java Flight Recorder** (`jcmd <pid> JFR.start`): ghi hiệu năng với chi phí thấp, dùng được trên production.

### 2.13. CI (GitHub Actions)
- Mỗi lần push hoặc mở PR: chạy `./mvnw verify` trên `ubuntu-latest`. Runner có sẵn Docker, nên Testcontainers chạy MySQL và Redis thật.
- Cache thư mục `~/.m2` để build nhanh.
- Thêm bước quét thư viện (Dependency-Check hoặc Dependabot) và build Docker image.
- Nhánh `main` chỉ nhận code khi CI xanh.

## 3. Áp dụng vào MiniBank

| Việc | Trạng thái | Giai đoạn |
|---|---|---|
| `X-Request-Id` + MDC, log truy cập kèm mẫu đường dẫn | Đã có | Khung |
| Health có `db`, `redis`; actuator chỉ mở `health` | Đã có | F0 |
| Timeout Redis 200 ms, Hikari 3 giây | Đã có | F0 |
| Readiness chỉ gồm thứ thiết yếu, tài liệu hóa cho load balancer | Cần làm | GĐ3 |
| Log JSON, gom về ELK | Cần làm | GĐ3 |
| Prometheus + Grafana, metric riêng ở mục 2.3 | Cần làm | GĐ3 |
| Dockerfile multi-stage, user không root, app chạy trong `compose.yaml` | Cần làm | GĐ3 (checkpoint: `docker compose up` chạy cả hệ thống) |
| Graceful shutdown, kiểm bằng cách tắt app giữa lúc load test | Cần làm | GĐ3 |
| k6 và báo cáo hiệu năng số 1 | Cần làm | GĐ3 |
| GitHub Actions chạy `./mvnw verify` | Nên làm sớm | Có thể làm ngay sau F0 |
| Tracing OpenTelemetry qua nhiều service và Kafka | Cần làm | GĐ4 |
| Bài tập sao lưu, khôi phục | Cần làm | GĐ3 |

## 4. Cách làm từng bước (GĐ3)
1. Thêm `micrometer-registry-prometheus`, mở `/actuator/prometheus`. Đặt `management.server.port` riêng để endpoint này không đi qua cổng công khai.
2. Thêm Prometheus và Grafana vào `compose.yaml`. Import dashboard JVM và Spring Boot có sẵn, rồi tự thêm bảng cho metric MiniBank.
3. Ghi metric `minibank.ratelimit.rejected` và `minibank.ratelimit.fail_open` bằng `MeterRegistry` trong `RateLimitFilter` và `RedisRateLimiter`.
4. Cấu hình readiness group, thử lại: dừng Redis thì readiness vẫn 200, dừng MySQL thì readiness 503.
5. Bật log JSON. Thêm Filebeat, Elasticsearch và Kibana (hoặc OpenSearch). Tìm toàn bộ log của một `requestId`.
6. Viết Dockerfile multi-stage, chạy app trong compose, kiểm `docker compose up` từ đầu trên máy sạch.
7. Viết kịch bản k6, chạy smoke → load → stress. Ghi số liệu vào `docs/bao-cao/`: nút thắt ở đâu, sửa gì, số liệu trước/sau.
8. GitHub Actions: workflow `ci.yml` chạy `./mvnw verify` trong thư mục `spring-api`.

## 5. Lỗi hay gặp và đánh đổi
- Load balancer kiểm `/actuator/health` tổng, nên một phụ thuộc phụ chết kéo sập cả hệ thống.
- Đưa phụ thuộc bên ngoài vào liveness, khiến container bị khởi động lại liên tục mà không giải quyết được gì.
- Nhìn thời gian phản hồi trung bình thay vì p95/p99.
- Tag metric có nhiều giá trị (userId).
- Log quá nhiều ở mức INFO: tốn tiền lưu trữ, khó tìm. Hoặc log quá ít: không điều tra được.
- Không có timeout.
- Mở `/actuator/*` ra internet (lộ biến môi trường, heap dump).
- Có backup nhưng chưa từng thử khôi phục.
- Load test trên máy cá nhân rồi kết luận về production. Số liệu chỉ có giá trị so sánh trước/sau trên cùng một môi trường.
- Đánh đổi: mỗi công cụ quan sát là thêm hạ tầng và chi phí. Bắt đầu từ log có mã request và vài metric RED, thêm dần khi cần.

## 6. Câu hỏi phỏng vấn
1. **Production đang chậm, làm gì đầu tiên?** Xem metric RED để biết API nào và từ lúc nào. Xem tài nguyên (Hikari, CPU DB). Lấy trace hoặc log của một request chậm. Thread dump nếu nghi bị nghẽn luồng.
2. **Liveness và readiness khác gì?** Liveness sai thì khởi động lại. Readiness sai thì ngừng gửi request. Kể phát hiện Redis chết: health tổng 503 nhưng readiness 200.
3. **Vì sao nhìn p99 mà không nhìn trung bình?** Trung bình che đuôi chậm. Đuôi chậm thường là triệu chứng của nghẽn.
4. **Request đi qua 3 service, làm sao ghép log?** Truyền `traceId` qua `traceparent` (HTTP) và header Kafka, ghi `traceId` vào MDC.
5. **Graceful shutdown hoạt động thế nào?** Ngừng nhận request mới, chờ request đang chạy trong một khoảng thời gian, rồi đóng tài nguyên.
6. **Vì sao mọi lời gọi ra ngoài cần timeout?** Không có timeout thì một phụ thuộc chậm giữ luồng mãi, hết luồng là app treo. Kể cấu hình Redis 200 ms.
7. **Sao lưu MySQL thế nào cho nhất quán?** `mysqldump --single-transaction` với InnoDB, cộng binlog để khôi phục về một thời điểm. Định kỳ thử khôi phục.
8. **Thread dump giúp gì?** Thấy luồng đang chờ gì: bể kết nối cạn, khóa, deadlock.
9. **Docker image cho Java nên làm thế nào?** Multi-stage hoặc buildpacks, chạy user không root, không chứa bí mật, đặt giới hạn bộ nhớ.

## 7. Đọc thêm
- Spring Boot Actuator, health groups, Kubernetes probes, metrics, tracing, structured logging, graceful shutdown: https://docs.spring.io/spring-boot/reference/actuator/index.html
- Micrometer: https://docs.micrometer.io/micrometer/reference/
- Prometheus: https://prometheus.io/docs/introduction/overview/
- Grafana: https://grafana.com/docs/grafana/latest/
- OpenTelemetry: https://opentelemetry.io/docs/
- k6: https://grafana.com/docs/k6/latest/
- The Twelve-Factor App: https://12factor.net/
- Testcontainers: https://testcontainers.com/
- GitHub Actions: https://docs.github.com/en/actions
- MySQL backup và recovery: https://dev.mysql.com/doc/refman/8.4/en/backup-and-recovery.html
- Google, *Site Reliability Engineering* (đọc miễn phí): https://sre.google/books/
