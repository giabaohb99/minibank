# Thiết kế 02: Tầng middleware

"Middleware" là mọi thứ chạy **quanh** controller: trước khi request vào và sau khi response ra. Đây là chỗ đặt những việc áp dụng cho mọi API (mã truy vết, rate limit, xác thực, log, xử lý lỗi), để controller chỉ còn nghiệp vụ.

Code đang chạy: `spring-api/src/main/java/vn/io/baohuynh/minibank/shared/`.

## 1. Vì sao cần

Không có middleware thì mỗi controller phải tự: đọc token, kiểm quyền, đếm rate limit, ghi log, bắt lỗi. Viết 50 lần thì sẽ sót 1 lần, và lần sót đó là lỗ hổng. Đặt một chỗ thì áp cho tất cả, kể cả module viết sau này.

## 2. Các lớp, từ ngoài vào trong

```
 Request HTTP
   |
   v
 [Tomcat]  đọc socket, dựng HttpServletRequest, giới hạn kích thước header/body
   |
   v
 [Servlet Filter chain]   <- chạy cho MỌI request, kể cả /actuator, /swagger, file tĩnh
   |   RequestIdFilter         (Order HIGHEST)       gắn X-Request-Id, MDC
   |   RateLimitFilter         (Order HIGHEST+10)    429 nếu hết lượt
   |   Spring Security chain   (Order -100)          xác thực JWT và kiểm quyền khi bật
   v
 [DispatcherServlet]  cửa vào Spring MVC: tìm controller nào xử lý đường dẫn này
   |
   v
 [HandlerInterceptor]     <- chỉ chạy khi đã tìm ra controller; biết controller nào, mẫu đường dẫn nào
   |   AccessLogInterceptor.preHandle      ghi giờ bắt đầu
   v
 [Argument resolver + @Valid]   đọc JSON thành DTO, kiểm @NotBlank, @Positive...   -> 400
   |
   v
 [Controller] -> [Service: proxy AOP @Transactional] -> [Repository] -> MySQL
   |
   v  (ném exception ở bất cứ đâu trong MVC)
 [@RestControllerAdvice GlobalExceptionHandler]   đổi exception thành ProblemDetail
   |
   v
 [HandlerInterceptor.afterCompletion]   AccessLogInterceptor ghi: POST /api/v1/... -> 201 (12 ms)
   |
   v
 Filter chain chạy nốt phần "sau chain.doFilter" theo thứ tự ngược lại (RequestIdFilter xóa MDC)
   |
   v
 Response HTTP
```

## 3. Chọn lớp nào cho việc nào

| Lớp | Biết được gì | Không biết | Dùng cho |
|---|---|---|---|
| **Filter** | Request thô: URL, header, IP, body (đọc một lần) | Controller nào xử lý | Việc cần chạy sớm nhất và cho mọi request: mã truy vết, rate limit, xác thực, CORS, nén |
| **Spring Security filter** | Như Filter, cộng người dùng đã xác thực | | Xác thực, phân quyền theo URL, CSRF, header bảo mật |
| **HandlerInterceptor** | Controller và hàm sẽ chạy, mẫu đường dẫn `/accounts/{number}` | Body đã đọc thành object | Log truy cập theo mẫu đường dẫn, đo thời gian theo API, kiểm annotation riêng trên controller |
| **@Valid / validator** | DTO đã đọc từ JSON | | Kiểm định dạng dữ liệu vào |
| **AOP (aspect)** | Tham số và kết quả của hàm service | HTTP | Transaction, audit log theo hàm nghiệp vụ, đo thời gian hàm, retry |
| **@RestControllerAdvice** | Exception ném ra trong MVC | Exception ném trong Filter | Đổi exception thành phản hồi lỗi thống nhất |

Hai luật dễ quên:

1. **Exception ném trong Filter không tới được `@RestControllerAdvice`**, vì Filter chạy ngoài Spring MVC. `RateLimitFilter` vì thế chuyển exception cho `HandlerExceptionResolver`, nhờ vậy lỗi 429 vẫn ra cùng định dạng ProblemDetail.
2. **Thứ tự filter là thứ tự đánh số `@Order`, số nhỏ chạy trước.** `RequestIdFilter` phải chạy trước `RateLimitFilter`, để request bị chặn vẫn có mã truy vết.

## 4. Các thành phần đang có

### 4.1 RequestIdFilter
- Client gửi `X-Request-Id` hợp lệ (8-64 ký tự chữ, số, gạch ngang) thì dùng lại, không thì sinh UUID.
- Đặt vào MDC (`requestId`): mọi dòng log trong request tự có mã, nhờ cấu hình `logging.pattern.level`.
- Gắn lại vào header response.
- `MDC.remove` trong `finally`. Tomcat dùng lại luồng, quên xóa thì request sau mang mã của request trước.
- Vì sao kiểm định dạng: client gửi chuỗi chứa xuống dòng sẽ giả được dòng log (log injection).

### 4.2 RateLimitFilter + RateLimiter
- Chỉ áp cho `/api/**`. Health check và Swagger không tính.
- Hai mức: **đọc** (GET/HEAD: dồn 60, hồi 10/giây) và **ghi** (dồn 10, hồi 1/giây). Lệnh ghi tốn tài nguyên và nguy hiểm hơn khi bị spam.
- Khóa hiện tại: `read|write` + IP. Từ F6 đổi thành `userId` khi đã đăng nhập (IP dùng chung sau NAT công ty thì chặn oan cả văn phòng).
- Bộ đếm là interface `RateLimiter`, có hai bản: `RedisRateLimiter` (mặc định) và `InMemoryRateLimiter`.
- Redis chết thì cho qua ([ADR-0006](../adr/0006-rate-limit-redis-fail-open.md)).
- Header trả về: `RateLimit-Limit`, `RateLimit-Remaining`, và `Retry-After` khi bị chặn.

### 4.3 AccessLogInterceptor
- Ghi một dòng mỗi request: method, **mẫu** đường dẫn (`/api/v1/accounts/{number}`, không phải số thật), mã trả về, thời gian.
- Dùng mẫu đường dẫn để gom số liệu theo API, và để không rải số tài khoản thật vào log.

### 4.4 GlobalExceptionHandler
- Một chỗ duy nhất đổi exception thành ProblemDetail. Bảng map ở [quy ước 01, mục 7](../quy-uoc/01-dat-ten-trong-code.md#7-exception).
- Exception lạ (không map) thì trả 500 với thông báo chung, log đầy đủ kèm mã request. Không lộ stack trace ra ngoài.

## 5. Rate limit: chọn thuật toán

| Thuật toán | Cách làm | Ưu | Nhược |
|---|---|---|---|
| Cửa sổ cố định | Đếm theo phút; sang phút mới thì về 0 | Đơn giản nhất (`INCR` + `EXPIRE`) | Dồn ở ranh giới: 59 giây và giây 61 được gấp đôi |
| Nhật ký trượt | Lưu thời điểm từng request, đếm trong 60 giây gần nhất | Chính xác | Tốn bộ nhớ theo số request |
| Cửa sổ trượt có đếm | Trộn 2 cửa sổ cố định theo tỷ lệ thời gian | Gần chính xác, rẻ | Ước lượng |
| **Token bucket** (đang dùng) | Thùng chứa N lượt, hồi đều R lượt/giây | Cho phép dồn ngắn, giới hạn tốc độ dài hạn; 2 số dễ hiểu | Phải lưu 2 giá trị |
| Leaky bucket | Hàng đợi chảy ra với tốc độ đều | Đầu ra rất đều | Request phải chờ, tăng độ trễ |

**Đặt rate limit ở đâu?**

| Chỗ | Chặn được | Ghi chú |
|---|---|---|
| CDN / WAF (Cloudflare) | DDoS lớn theo IP | Không biết người dùng là ai |
| Gateway / nginx | Theo IP, theo API key | Rẻ, chặn trước khi vào app |
| **Trong app** (đang làm) | Theo người dùng, theo loại nghiệp vụ | Biết ngữ cảnh: "mỗi khách 5 lần nhập OTP" chỉ app làm được |

Hệ thống thật dùng nhiều lớp cùng lúc. MiniBank làm ở app để học, GĐ4 thêm ở gateway.

## 6. Những thành phần sẽ thêm

| Thành phần | Lớp | Khi nào | Ghi chú |
|---|---|---|---|
| Spring Security + JWT | Security filter chain | Nền đã dựng, hoàn thiện ở F6 | Spring Security kiểm Bearer JWT. F6 bổ sung cấp token, phân quyền nghiệp vụ và kiểm token thu hồi trong Redis. |
| Kiểm quyền sở hữu | Service | F6 | Không đặt ở filter: filter không biết tài khoản thuộc về ai |
| Idempotency | Service (hoặc interceptor) | F4 | Cần biết người dùng và kết quả lần đầu; đặt ở service dễ test nhất |
| CORS | Security | Khi có web client | Chỉ cho phép đúng nguồn, không dùng `*` |
| Header bảo mật | Security | F6 | `Strict-Transport-Security`, `X-Content-Type-Options`, `Cache-Control: no-store` cho dữ liệu tiền |
| Giới hạn kích thước | Tomcat + Spring | F0+ | `server.tomcat.max-http-form-post-size`, `spring.servlet.multipart.max-file-size` |
| Audit log | AOP trên service | GĐ5 | `@Audited("TRANSFER_APPROVE")`, ghi ai, lúc nào, cái gì |
| Metric theo API | Micrometer (có sẵn trong Actuator) | GĐ3 | `http.server.requests` theo mẫu đường dẫn |
| Trace phân tán | Micrometer Tracing / OpenTelemetry | GĐ4 | `traceId` thay vai trò `X-Request-Id` khi có nhiều service |

## 7. Cách thêm một filter mới (từng bước)

Ví dụ: chặn request có body lớn hơn 64 KB trên `/api/**`.

1. Tạo class trong `shared/web/`, kế thừa `OncePerRequestFilter` (bảo đảm chạy đúng một lần mỗi request, kể cả khi có forward nội bộ).
2. Gắn `@Component` và `@Order(...)`. Chọn số theo vị trí mong muốn trong bảng ở mục 2. Filter này nên chạy sau `RequestIdFilter`.
3. Ghi đè `shouldNotFilter` để bỏ qua đường dẫn không liên quan.
4. Trong `doFilterInternal`: kiểm `request.getContentLengthLong()`. Vượt thì chuyển một exception cho `HandlerExceptionResolver` rồi `return`, **không** gọi `chain.doFilter`. Hợp lệ thì gọi `chain.doFilter(request, response)`.
5. Thêm exception mới vào `GlobalExceptionHandler` (413 Payload Too Large).
6. Viết test tích hợp kế thừa `IntegrationTest`: gửi body lớn nhận 413 kèm ProblemDetail, gửi body nhỏ đi qua bình thường.
7. Thêm một request vào Postman.

## 8. Lỗi hay gặp

| Lỗi | Hậu quả | Cách tránh |
|---|---|---|
| Đọc body trong filter | Controller nhận body rỗng (stream chỉ đọc được một lần) | Bọc bằng `ContentCachingRequestWrapper`, hoặc đừng đọc body ở filter |
| Quên `return` sau khi chặn | Vừa trả 429 vừa chạy tiếp vào controller | Viết test kiểm controller không được gọi |
| ThreadLocal/MDC không xóa | Log của request sau mang mã của request trước | Xóa trong `finally` |
| Chạy việc nặng trong filter cho mọi request | Health check và file tĩnh cũng chậm | `shouldNotFilter` |
| Tin `X-Forwarded-For` từ client | Kẻ tấn công đổi IP giả để né rate limit | Chỉ tin khi đi qua proxy của mình (`server.forward-headers-strategy`) |
| Gọi Redis/DB không có timeout trong filter | Hệ thống ngoài chậm thì mọi request treo | Timeout ngắn, xác định trước hành vi khi lỗi |
| Bắt quyền ở controller thay vì service | Gọi service từ chỗ khác (batch, sự kiện) là lọt | Kiểm quyền sở hữu trong service |

## 9. Câu hỏi phỏng vấn

1. **Filter và Interceptor khác nhau thế nào?** Filter thuộc Servlet, chạy trước DispatcherServlet, cho mọi request, không biết controller. Interceptor thuộc Spring MVC, biết handler, chạy sau khi đã tìm ra controller.
2. **Vì sao `@ControllerAdvice` không bắt được lỗi trong filter? Xử lý ra sao?** Filter nằm ngoài MVC. Chuyển cho `HandlerExceptionResolver`, hoặc tự ghi response, hoặc thêm một filter bắt lỗi ở ngoài cùng.
3. **Spring Security nằm ở đâu trong chuỗi?** Là một filter (`DelegatingFilterProxy` → `FilterChainProxy`) chứa chuỗi filter riêng của nó.
4. **`@Transactional` hoạt động thế nào? Vì sao gọi hàm `@Transactional` từ chính class đó không có tác dụng?** Spring bọc bean bằng proxy. Gọi nội bộ đi thẳng vào đối tượng thật, không qua proxy.
5. **Chọn thuật toán rate limit nào, vì sao?** Token bucket: cho dồn ngắn, 2 tham số, cài nguyên tử bằng Lua trong Redis.
6. **Rate limit chạy trên nhiều instance thì làm sao?** Bộ đếm chung ở Redis, thao tác nguyên tử bằng Lua, dùng giờ của Redis.
7. **Redis chết thì rate limit làm gì?** Tùy loại giới hạn. Chống lạm dụng chung thì cho qua (fail-open). Chống dò mật khẩu/OTP thì chặn (fail-closed). Nêu được đánh đổi.
8. **Làm sao truy vết một request qua log?** Mã request trong MDC, trả về header, sau là trace phân tán.

## 10. Đọc thêm

- Spring Framework, Web MVC: Filters, Interceptors, Exceptions: https://docs.spring.io/spring-framework/reference/web/webmvc.html
- Spring Security, Architecture (cách filter chain hoạt động): https://docs.spring.io/spring-security/reference/servlet/architecture.html
- IETF draft "RateLimit header fields for HTTP" (nguồn của header `RateLimit-*`)
- Stripe Engineering, "Scaling your API with rate limiters"
- Alex Xu, *System Design Interview* tập 1, chương "Design a Rate Limiter"
