# MiniBank API (Spring Boot)

REST API của MiniBank trên Spring Boot 4.2, Java 21, MySQL 8.4, Redis 7.4. Hiện có module `customer` (F1: hồ sơ khách hàng), module mẫu `account` (mở tài khoản, xem, nạp tiền) và phần dùng chung: xử lý lỗi, mã request, log truy cập, rate limit đếm bằng Redis.

Tài liệu đi kèm: [đặc tả F0-F8](../docs/02-dac-ta-api-spring.md), [thiết kế hệ thống](../docs/thiet-ke/README.md), [quy ước](../docs/quy-uoc/README.md).

## Chạy

Cần Docker Desktop đang chạy. Cài JDK 21 nếu muốn chạy Maven hoặc debug API trực tiếp trong IDE. Chạy các lệnh PowerShell dưới đây từ thư mục `spring-api`.

**Lần đầu:** tạo file `.env` chứa mật khẩu (file này không được commit):

```powershell
Copy-Item .env.example .env
```

Mở `.env`, đổi `MYSQL_PASSWORD` và `MYSQL_ROOT_PASSWORD` thành chuỗi bất kỳ.

**Chạy cả hệ thống trong Docker:**

```powershell
docker compose up -d --build --wait
docker compose ps
```

Trong Docker Desktop, nhóm `minibank` có ba container `api`, `mysql` và `redis`. API dùng cổng `8080` trong container và được mở ở `127.0.0.1:8095` trên máy. Nếu đổi `API_PORT` trong `.env`, sửa `baseUrl` của Postman sang cùng cổng. Xem log API bằng `docker compose logs -f api`.

**Tự cập nhật khi lưu code:** sau khi hệ thống đã chạy, mở một terminal ở `spring-api` và chạy:

```powershell
docker compose watch --no-up api
```

Giữ terminal này mở trong lúc code. Khi lưu file trong `src/main` hoặc `pom.xml`, Compose build và thay container API. MySQL và Redis tiếp tục chạy. Đợi [health](http://127.0.0.1:8095/actuator/health) báo `UP` rồi gửi request Postman.

**Chạy API trên máy để debug trong IDE:** dừng riêng container API bằng `docker compose stop api`, bật DB và Redis bằng `docker compose up -d mysql redis`, rồi chạy `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8095"`.

**Chạy test** (tự bật MySQL, Redis riêng trong Docker qua Testcontainers, không đụng dữ liệu của `docker compose`):

```powershell
.\mvnw.cmd test
```

**Địa chỉ hữu ích:**
- Swagger (xem và bấm thử API): http://127.0.0.1:8095/swagger-ui.html
- Health: http://127.0.0.1:8095/actuator/health (có trạng thái `db`, `redis`). Load balancer thì kiểm `/actuator/health/readiness` ([ADR-0006](../docs/adr/0006-rate-limit-redis-fail-open.md)).
- Postman: import `postman/minibank.postman_collection.json` và `postman/local.postman_environment.json`, chọn environment "MiniBank local".
- Xem dữ liệu: `docker compose exec mysql mysql -uminibank -p minibank` (gõ mật khẩu trong `.env`), Redis: `docker compose exec redis redis-cli`.

**Dừng:** `docker compose stop` (giữ dữ liệu), `docker compose down -v` (xóa sạch dữ liệu).

Trên Windows mà Java báo `Unable to establish loopback connection`, thường là do thư mục tạm có đường dẫn quá dài. Tạo một thư mục ngắn, ví dụ `D:\tmp\uds`, rồi thêm `-Djdk.net.unixdomain.tmpdir=D:\tmp\uds` vào lệnh `java`, hoặc `"-DargLine=-Djdk.net.unixdomain.tmpdir=D:\tmp\uds"` vào lệnh `mvnw test`.

### F0 đã dựng những gì (để tự làm lại được)

1. `compose.yaml`: API, MySQL 8.4 và Redis 7.4, chỉ mở cổng trên `127.0.0.1`. MySQL và Redis lưu dữ liệu trong volume. API chờ cả hai dịch vụ sẵn sàng và kết nối qua tên dịch vụ trong mạng Compose. Mật khẩu lấy từ `.env`.
2. `pom.xml`: bỏ H2, thêm `mysql-connector-j`, `flyway-mysql`, `spring-boot-starter-data-redis`, Testcontainers (`testcontainers-mysql`).
3. `application.yml`: `spring.config.import: optional:file:.env[.properties]` để app đọc cùng file `.env`; Hibernate ghi giờ UTC; Redis timeout 200 ms.
4. `V1__create_accounts.sql` viết lại theo cú pháp MySQL và [quy ước 02](../docs/quy-uoc/02-co-so-du-lieu.md): `AUTO_INCREMENT`, `DECIMAL(19,2)`, `DATETIME(6)`, ràng buộc có tên, `CHECK (balance >= 0)`. Sau đó V3, V4 đổi cột thời điểm sang `BIGINT` micro giây ([ADR-0007](../docs/adr/0007-thoi-gian-epoch-micro-va-gio-viet-nam.md)).
5. Rate limit: `RateLimiter` thành interface, có `RedisRateLimiter` (Lua chạy nguyên tử trong Redis, `resources/ratelimit/token_bucket.lua`) và `InMemoryRateLimiter`. Chọn bằng `minibank.rate-limit.store`.
6. Test: lớp cha `support/IntegrationTest` bật MySQL + Redis một lần cho cả lượt test; `RedisRateLimiterTest` chứng minh 2 bản app dùng chung bộ đếm, 100 luồng không vượt giới hạn, Redis chết thì cho qua mà không treo.
7. `GlobalExceptionHandler` thêm lưới an toàn: lỗi không lường trước trả 500 với thông báo chung, không lộ chi tiết.
8. `postman/`: collection gồm health, 7 request của module tài khoản, và thư mục thử rate limit.

## Cấu trúc thư mục

Chia theo **module nghiệp vụ** trước, trong mỗi module mới chia theo **tầng**.

```
src/main/java/vn/io/baohuynh/minibank/
├── MinibankApiApplication.java      điểm khởi động, nằm ở package gốc để Spring quét được mọi package con
│
├── customer/                        MODULE F1: hồ sơ khách hàng (cùng cấu trúc api/application/domain)
├── account/                         MODULE nghiệp vụ: mọi thứ về tài khoản nằm trong đây
│   ├── api/                         tầng web: nhận HTTP, @Valid, đổi entity <-> DTO
│   │   ├── AccountController.java
│   │   └── dto/                     hình dạng JSON vào/ra (record)
│   ├── application/                 ca sử dụng: mở tài khoản, nạp tiền. Ranh giới @Transactional
│   │   └── AccountService.java
│   └── domain/                      lõi nghiệp vụ: entity + luật, repository, exception của module
│       ├── Account.java
│       ├── AccountRepository.java
│       └── AccountNotFoundException.java
│
└── shared/                          dùng chung cho MỌI module, không được import ngược vào module nào
    ├── error/                       exception gốc (NotFoundException)
    ├── web/                         filter mã request, interceptor log, xử lý lỗi tập trung, WebConfig
    └── ratelimit/                   interface RateLimiter + bản Redis, bản bộ nhớ; filter chặn 429

src/main/resources/
├── application.yml                  cấu hình (database, Redis, rate limit, log)
├── db/migration/V1__create_accounts.sql   Flyway: mỗi lần đổi bảng là một file V2, V3...
└── ratelimit/token_bucket.lua       thuật toán rate limit chạy trong Redis

src/test/java/.../support/IntegrationTest.java   lớp cha test tích hợp: MySQL + Redis thật (Testcontainers)
compose.yaml, .env.example           MySQL + Redis cho máy cá nhân
postman/                             collection và environment để import vào Postman
```

### Luật phụ thuộc giữa các tầng

```
api  ──►  application  ──►  domain
 │                            ▲
 └──── shared ◄───────────────┘   (ai cũng dùng được shared, shared không dùng ai)
```

- `domain` không biết HTTP, JSON hay Spring MVC. Luật nghiệp vụ (ví dụ "nạp tiền phải > 0") nằm trong entity, test được bằng Java thuần (`AccountTest`).
- `application` không biết HTTP. Đổi REST sang gRPC hay Kafka thì chỉ thêm tầng vào mới, không sửa service.
- `api` không chứa luật, không gọi thẳng repository.
- Module này không gọi vào `domain` của module khác. Cần thì gọi qua service (`application`) của module đó.

### Vì sao chia theo module trước, không gom kiểu `controller/`, `service/`, `repository/`?

Gom theo tầng (cách của `spring-petclinic-rest`) dễ hiểu lúc nhỏ. Nhưng khi có 10 module, thư mục `service/` có 40 file lẫn lộn, sửa một tính năng phải mở 5 thư mục. Chia theo module thì:

- Sửa "chuyển tiền" chỉ mở `transfer/`.
- Thấy rõ module nào phụ thuộc module nào.
- Sau này tách một module thành service riêng (microservice) chỉ cần nhấc cả thư mục ra.

Kiểu này gọi là **modular monolith**: một ứng dụng, nhưng chia ranh giới như nhiều service.

## Đường đi của một request

```
HTTP request
  │
  ▼  RequestIdFilter      (Filter, thứ tự 1)  gắn X-Request-Id, đưa vào MDC để mọi dòng log có mã
  ▼  RateLimitFilter      (Filter, thứ tự 2)  hết thẻ thì trả 429 NGAY, không vào tới controller
  ▼  Spring Security      (khi bật)          xác thực Bearer JWT, kiểm quyền theo luật đã khai báo
  ▼  DispatcherServlet    Spring MVC chọn controller
  ▼  AccessLogInterceptor (Interceptor)       đo thời gian, log theo mẫu đường dẫn /accounts/{number}
  ▼  AccountController    @Valid kiểm tra DTO, sai thì 400
  ▼  AccountService       @Transactional
  ▼  AccountRepository    Spring Data JPA sinh SQL
  ▼  MySQL 8.4

Lỗi ở bất kỳ đâu ──► GlobalExceptionHandler ──► JSON theo chuẩn ProblemDetail (RFC 9457)
```

### Xác thực và mã HTTP

`shared/security/ApiSecurityConfig` nhận `Authorization: Bearer <access_token>` cho `/api/**`. Spring Security kiểm chữ ký HS256, hạn `exp`, chủ thể `sub`, `iss=minibank`, `aud=minibank-api` và `token_use=access`. Nếu token mang `roles: ["CHECKER"]`, endpoint có thể kiểm bằng `@PreAuthorize("hasRole('CHECKER')")`.

Mặc định `MINIBANK_SECURITY_ENABLED=false` để chạy bài tập F1 trên máy cá nhân. Để thử xác thực, đặt `MINIBANK_SECURITY_ENABLED=true` và `JWT_SECRET` trong `.env`, rồi chạy `docker compose up -d --wait` để áp dụng biến môi trường mới. Khóa HS256 cần ít nhất 32 byte ngẫu nhiên, mã hóa Base64. Test `ApiSecurityTest` tự ký token trong môi trường kiểm thử. Login, cấp và thu hồi token thuộc F6.

| HTTP status | Khi nào |
|---|---|
| `400` | JSON hỏng hoặc trường gửi lên sai định dạng |
| `401` | Thiếu access token hoặc token không hợp lệ |
| `403` | Đã xác thực nhưng thiếu quyền cần thiết |
| `404` / `409` | Không tìm thấy / trùng dữ liệu hoặc xung đột trạng thái |
| `422` | Yêu cầu hợp lệ về định dạng nhưng vi phạm luật nghiệp vụ. Ném exception kế thừa `BusinessRuleException`. |
| `429` | Hết lượt rate limit |
| `500` | Lỗi hệ thống bất ngờ. Response trả thông báo chung và header `X-Request-Id` để tra log. |

Trong Postman, kiểm HTTP status bằng `pm.response.to.have.status(422)`. Body lỗi có dạng `application/problem+json` và trường `status` khớp với HTTP status.

**Filter hay Interceptor?**

| | Filter | Interceptor |
|---|---|---|
| Thuộc | Servlet (chạy trước Spring MVC) | Spring MVC |
| Biết controller nào xử lý? | Không | Có (`handler`, mẫu đường dẫn) |
| Dùng cho | Việc phải làm sớm, chặn sớm: mã request, rate limit, CORS, bảo mật | Việc cần biết route: log theo route, đo thời gian, kiểm quyền theo annotation |
| Lỗi ném ra có tới `@RestControllerAdvice`? | Không, phải tự chuyển (`RateLimitFilter` chuyển qua `HandlerExceptionResolver`) | Có |

## Rate limit

Thuật toán **token bucket**, mỗi IP một thùng, tách mức đọc và ghi. Bộ đếm nằm trong Redis nên mọi bản app dùng chung ([thiết kế 02, mục 5](../docs/thiet-ke/02-tang-middleware.md#5-rate-limit-chọn-thuật-toán)):

| Mức | Áp cho | Dồn tối đa | Tốc độ đổ lại |
|---|---|---|---|
| `read` | GET, HEAD | 60 request | 10 / giây |
| `write` | POST, PUT, PATCH, DELETE | 10 request | 1 / giây |

- Response luôn có `RateLimit-Limit`, `RateLimit-Remaining`. Bị chặn thì trả `429` kèm `Retry-After`.
- Chỉnh số trong `application.yml` (`minibank.rate-limit.*`), hoặc bằng biến môi trường, ví dụ `MINIBANK_RATELIMIT_WRITE_CAPACITY=20`.
- `/actuator/**` và Swagger không bị giới hạn.

Giới hạn hiện tại, cố ý để dành cho các bài sau:

1. **Redis chết thì cho qua** (fail-open) và ghi cảnh báo, lý do ở [ADR-0006](../docs/adr/0006-rate-limit-redis-fail-open.md). Muốn chạy không cần Redis: `minibank.rate-limit.store=memory`.
2. **Theo IP:** sau Spring Security thì đổi sang theo user đã đăng nhập. Không dùng header API key khi chưa xác thực, vì client đổi khóa bừa là được thùng mới.
3. **Sau proxy** (nginx, Cloudflare): bật `server.forward-headers-strategy=native` và chỉ tin `X-Forwarded-For` từ proxy của mình.

## Thêm một module mới (ví dụ `transfer`)

1. Tạo `transfer/domain`: entity `Transfer` với luật nghiệp vụ, `TransferRepository`, `TransferNotFoundException extends NotFoundException` (có 404 ngay, không sửa `shared`).
2. Tạo `transfer/application/TransferService` với `@Transactional`. Cần tài khoản thì gọi `AccountService`, không gọi `AccountRepository`.
3. Tạo `transfer/api`: controller ở `/api/v1/transfers` và DTO.
4. Thêm `db/migration/V2__create_transfers.sql` theo [quy ước 02](../docs/quy-uoc/02-co-so-du-lieu.md).
5. Test: luật ở `domain` (Java thuần), API ở test tích hợp kế thừa `IntegrationTest` như `AccountApiTest`.
6. Thêm request vào `postman/minibank.postman_collection.json`.

Filter, rate limit, xử lý lỗi và log tự áp cho module mới, không phải đăng ký gì thêm.

## Dùng chung thời gian, JSON và kiểm tra dữ liệu

- `shared/time` cung cấp `Clock` cho service. Entity nhận `Instant`. JPA dùng `EpochMicrosConverter` để đọc và ghi `BIGINT` theo micro giây từ Unix epoch (V3 cho tài khoản, V4 cho khách hàng).
- Tên trường JSON là `snake_case` cho cả request và response, cấu hình một chỗ ở `spring.jackson.property-naming-strategy` trong `application.yml`. Field Java vẫn `camelCase`, không cần `@JsonProperty` (trừ khi tên JSON khác hẳn tên field, như `time_created`).
- `shared/web/ApiTime` định nghĩa tên JSON và định dạng giờ Việt Nam. Trong DTO, dùng `@JsonProperty(ApiTime.CREATED_AT)` và gọi `ApiTime.format(...)` trong `from(...)`. Đổi `CREATED_AT` sẽ đổi tên trường ở cả hai API.
- `shared/validation` chứa `@NationalId` và `@PhoneNumber`. Đặt trên trường của request DTO rồi dùng `@Valid @RequestBody` ở controller. `GlobalExceptionHandler` trả HTTP 400 với lỗi từng trường. Entity kiểm luật nghiệp vụ.

## Mở rộng sau này

| Việc | Thay đổi |
|---|---|
| Đăng nhập, phân quyền | `spring-boot-starter-security` + JWT. Filter của Security chen giữa RateLimitFilter và DispatcherServlet |
| Kiểm ranh giới module tự động | Spring Modulith: một test `ApplicationModules.of(...).verify()` báo lỗi khi module gọi lén vào bên trong module khác |
| Chống bấm 2 lần trừ 2 lần | Header `Idempotency-Key` + bảng lưu kết quả |
| Phân trang | `Pageable` ở controller, `Page<Account>` ở repository |
| Truy vết, số liệu | Micrometer + OpenTelemetry. `X-Request-Id` thay bằng trace id |

## Repo mẫu nên đọc

Đều đang được cập nhật và đã lên Spring Boot 4.2 (kiểm tra ngày 16/12/2026):

| Repo | Đọc để học |
|---|---|
| [spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic) | Mẫu chính thức của Spring, chia theo tính năng (`owner/`, `vet/`). Giao diện Thymeleaf, không phải REST |
| [spring-petclinic/spring-petclinic-rest](https://github.com/spring-petclinic/spring-petclinic-rest) | Bản REST: chia theo tầng (`rest/controller`, `service`, `repository`, `mapper`), có security, versioning API |
| [sivaprasadreddy/spring-modular-monolith](https://github.com/sivaprasadreddy/spring-modular-monolith) | Modular monolith với Spring Modulith: mỗi module có `domain/`, `web/`, giao tiếp qua event. Gần với cấu trúc ở đây nhất |
| [raeperd/realworld-springboot-java](https://github.com/raeperd/realworld-springboot-java) | API kiểu Medium đầy đủ, tách `application` / `domain` / `infrastructure` |
| [thombergs/buckpal](https://github.com/thombergs/buckpal) | Kiến trúc lục giác (hexagonal), ví dụ cũng là tài khoản ngân hàng. Đọc để hiểu ý tưởng, repo ít cập nhật (2024) |
