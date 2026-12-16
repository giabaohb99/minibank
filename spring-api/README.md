# MiniBank API (Spring Boot)

REST API của MiniBank trên Spring Boot 4.2, Java 21. Hiện có module `account` (mở tài khoản, xem, nạp tiền) và phần dùng chung: xử lý lỗi, mã request, log truy cập, rate limit.

## Chạy

```bash
cd spring-api
./mvnw test                 # 21 test: đơn vị + tích hợp
./mvnw spring-boot:run      # chạy ở http://localhost:8080
```

- Swagger (xem và bấm thử API): http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health
- Xem database H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:minibank`, user `sa`)

Trên Windows mà Tomcat báo `Unable to establish loopback connection`, thêm `-Djdk.net.unixdomain.tmpdir=D:\tmp\uds` (thư mục ngắn, đã tạo sẵn) vào lệnh `java`.

## Cấu trúc thư mục

Chia theo **module nghiệp vụ** trước, trong mỗi module mới chia theo **tầng**.

```
src/main/java/vn/io/baohuynh/minibank/
├── MinibankApiApplication.java      điểm khởi động, nằm ở package gốc để Spring quét được mọi package con
│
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
    └── ratelimit/                   token bucket, filter chặn 429, cấu hình

src/main/resources/
├── application.yml                  cấu hình (database, rate limit, log)
└── db/migration/V1__create_accounts.sql   Flyway: mỗi lần đổi bảng là một file V2, V3...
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
  ▼  [Spring Security]    (sau này)           xác thực, phân quyền
  ▼  DispatcherServlet    Spring MVC chọn controller
  ▼  AccessLogInterceptor (Interceptor)       đo thời gian, log theo mẫu đường dẫn /accounts/{number}
  ▼  AccountController    @Valid kiểm tra DTO, sai thì 400
  ▼  AccountService       @Transactional
  ▼  AccountRepository    Spring Data JPA sinh SQL
  ▼  Database (H2, sau này PostgreSQL)

Lỗi ở bất kỳ đâu ──► GlobalExceptionHandler ──► JSON theo chuẩn ProblemDetail (RFC 9457)
```

**Filter hay Interceptor?**

| | Filter | Interceptor |
|---|---|---|
| Thuộc | Servlet (chạy trước Spring MVC) | Spring MVC |
| Biết controller nào xử lý? | Không | Có (`handler`, mẫu đường dẫn) |
| Dùng cho | Việc phải làm sớm, chặn sớm: mã request, rate limit, CORS, bảo mật | Việc cần biết route: log theo route, đo thời gian, kiểm quyền theo annotation |
| Lỗi ném ra có tới `@RestControllerAdvice`? | Không, phải tự chuyển (`RateLimitFilter` chuyển qua `HandlerExceptionResolver`) | Có |

## Rate limit

Thuật toán **token bucket**, mỗi IP một thùng, tách mức đọc và ghi:

| Mức | Áp cho | Dồn tối đa | Tốc độ đổ lại |
|---|---|---|---|
| `read` | GET, HEAD | 60 request | 10 / giây |
| `write` | POST, PUT, PATCH, DELETE | 10 request | 1 / giây |

- Response luôn có `RateLimit-Limit`, `RateLimit-Remaining`. Bị chặn thì trả `429` kèm `Retry-After`.
- Chỉnh số trong `application.yml` (`minibank.rate-limit.*`), hoặc bằng biến môi trường, ví dụ `MINIBANK_RATELIMIT_WRITE_CAPACITY=20`.
- `/actuator/**` và Swagger không bị giới hạn.

Giới hạn hiện tại, cố ý để dành cho các bài sau:

1. **Đếm trong bộ nhớ:** chỉ đúng khi chạy một bản ứng dụng. Chạy nhiều bản thì chuyển bộ đếm sang Redis (Bucket4j + Redis, hoặc tự viết bằng Lua).
2. **Theo IP:** sau Spring Security thì đổi sang theo user đã đăng nhập. Không dùng header API key khi chưa xác thực, vì client đổi khóa bừa là được thùng mới.
3. **Sau proxy** (nginx, Cloudflare): bật `server.forward-headers-strategy=native` và chỉ tin `X-Forwarded-For` từ proxy của mình.

## Thêm một module mới (ví dụ `transfer`)

1. Tạo `transfer/domain`: entity `Transfer` với luật nghiệp vụ, `TransferRepository`, `TransferNotFoundException extends NotFoundException` (có 404 ngay, không sửa `shared`).
2. Tạo `transfer/application/TransferService` với `@Transactional`. Cần tài khoản thì gọi `AccountService`, không gọi `AccountRepository`.
3. Tạo `transfer/api`: controller ở `/api/v1/transfers` và DTO.
4. Thêm `db/migration/V2__create_transfers.sql`.
5. Test: luật ở `domain` (Java thuần), API ở test tích hợp như `AccountApiTest`.

Filter, rate limit, xử lý lỗi và log tự áp cho module mới, không phải đăng ký gì thêm.

## Mở rộng sau này

| Việc | Thay đổi |
|---|---|
| PostgreSQL | Thêm driver `postgresql` và `flyway-database-postgresql`, đổi `spring.datasource.*`, test dùng Testcontainers |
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
