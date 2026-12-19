# 07. Bảo mật

Trạng thái: nền tảng có từ F0, phần chính làm ở F6-F7 (GĐ2) và GĐ5. Tài liệu sống, là đầu vào cho báo cáo bảo mật (sản phẩm số 3 trong [lộ trình](../00-muc-tieu-va-lo-trinh.md)).

Liên quan: [tầng middleware](02-tang-middleware.md), [Redis](04-redis-va-cache.md), [đặc tả F6-F7](../02-dac-ta-api-spring.md), [tình huống T05, T08, T09, T13, T14](../01-mo-ta-bai-toan.md#5-tình-huống-nghiệp-vụ-dùng-làm-bài-tập).

## 1. Vì sao cần

Ngân hàng là mục tiêu có giá trị nhất: lỗi bảo mật ở đây là mất tiền thật và mất giấy phép. Người phỏng vấn ở ngân hàng hay fintech gần như luôn hỏi:
- Làm sao khách A không xem được tài khoản của B?
- Bấm chuyển hai lần thì sao?
- Token bị lộ thì sao?
- Log có chứa dữ liệu nhạy cảm không?

Mục tiêu của tài liệu: mỗi rủi ro có **cách xử lý** và có **test chứng minh**.

## 2. Mô hình đe dọa ngắn (threat model)

| Ai tấn công | Muốn gì | Cửa vào | Chặn bằng |
|---|---|---|---|
| Khách hàng tò mò hoặc gian | Xem hoặc chuyển tiền từ tài khoản người khác | Đổi số tài khoản trên URL hoặc body | Kiểm quyền sở hữu ở service (T08) |
| Kẻ đánh cắp mật khẩu | Đăng nhập thay khách | Dò mật khẩu, dùng mật khẩu lộ từ nơi khác | Khóa sau 5 lần sai, OTP cho lệnh lớn, BCrypt |
| Kẻ đánh cắp token | Gọi API thay khách | XSS phía client, log lộ token | Token ngắn hạn, thu hồi, không log token |
| Bot spam | Làm sập hệ thống, dò dữ liệu | Gọi API hàng loạt | Rate limit (F0), giới hạn kích thước request |
| Người trong nội bộ | Tự duyệt lệnh của mình, sửa dấu vết | Quyền giao dịch viên | Maker-checker (T09), audit log chỉ ghi thêm |
| Đối tác giả mạo hoặc kẻ phát lại | Gửi lại một lệnh cũ hợp lệ | API đối tác | Ký HMAC + timestamp + nonce, mTLS (T14) |
| Kẻ có được bản sao DB hoặc backup | Đọc CCCD, số điện thoại | File backup, bản sao DB | Mã hóa cột nhạy cảm, quyền truy cập backup |

## 3. OWASP API Security Top 10 (bản 2023) ánh xạ vào MiniBank

| Mã | Rủi ro | Ở MiniBank là gì | Xử lý | Chức năng |
|---|---|---|---|---|
| API1 | Broken Object Level Authorization (BOLA / IDOR) | Khách đổi `{number}` để xem tài khoản người khác (T08) | Service luôn kiểm tài khoản thuộc user đang đăng nhập. Sai thì trả **404** | F6 |
| API2 | Broken Authentication | Dò mật khẩu, token không hết hạn | BCrypt, khóa đăng nhập, access token 15 phút, refresh token xoay vòng | F6 |
| API3 | Broken Object Property Level Authorization | Gửi thêm `"balance": 1000000000` khi mở tài khoản (mass assignment); response lộ trường nội bộ | DTO request riêng chỉ có trường cho phép sửa. DTO response riêng, không trả entity | F1, F2 (đã áp dụng từ khung) |
| API4 | Unrestricted Resource Consumption | Spam API, gửi body cực lớn, `size=1000000` | Rate limit, giới hạn kích thước request, `size` tối đa 100 | F0, F5 |
| API5 | Broken Function Level Authorization | Khách gọi API duyệt lệnh của kiểm soát viên | `@PreAuthorize` theo vai trò, test 403 cho từng API nhạy cảm | F6, F7 |
| API6 | Unrestricted Access to Sensitive Business Flows | Bot mở hàng loạt tài khoản, chia nhỏ lệnh để né OTP | Hạn mức ngày, giới hạn số tài khoản, theo dõi bất thường | F2, F4, F7 |
| API7 | Server Side Request Forgery (SSRF) | Nếu có API nhận URL (webhook đối tác) | Danh sách địa chỉ cho phép, không gọi URL do người dùng đưa vào | GĐ4 |
| API8 | Security Misconfiguration | Bật Swagger, H2 console, actuator đầy đủ trên production; trả stack trace | Tắt theo profile, actuator chỉ mở `health`, lỗi qua ProblemDetail không lộ chi tiết | F0 |
| API9 | Improper Inventory Management | API cũ `/v0` quên tắt vẫn chạy | Đường dẫn có phiên bản, danh sách API trong OpenAPI, gỡ API cũ có kế hoạch | Mọi chức năng |
| API10 | Unsafe Consumption of APIs | Tin hoàn toàn dữ liệu Napas trả về | Validate phản hồi đối tác, timeout, kiểm chữ ký | GĐ4 |

## 4. Khái niệm cốt lõi và cách áp dụng

### 4.1. Xác thực: session hay JWT

| | Session phía server | JWT tự chứa |
|---|---|---|
| Lưu ở đâu | Server (bộ nhớ hoặc Redis), client giữ cookie mã phiên | Client giữ token đã ký, server không lưu |
| Thu hồi | Xóa phiên là xong | Khó: phải có danh sách thu hồi hoặc để hết hạn |
| Mở rộng nhiều bản app | Cần kho phiên dùng chung | Bản nào cũng kiểm chữ ký được |
| Hợp với | Web cùng domain | API cho mobile, nhiều service |

MiniBank (F6) dùng JWT:
- **Access token 15 phút**: ngắn, để lộ thì thiệt hại có hạn.
- **Refresh token 7 ngày**: lưu ở server dưới dạng băm, **xoay vòng** mỗi lần dùng. Thấy một refresh token cũ bị dùng lại là dấu hiệu bị đánh cắp: thu hồi cả chuỗi.
- **Đăng xuất**: ghi `jti` vào Redis `jwt:revoked:{jti}` tới hết hạn token.
- Khóa ký đọc từ biến môi trường, không bao giờ commit. Kiểm `alg` cố định, không chấp nhận `none`.
- GĐ5 chuyển sang Keycloak (OAuth2 / OpenID Connect), app chỉ làm resource server.

### 4.2. Phân quyền
- **RBAC**: vai trò `CUSTOMER`, `TELLER`, `CHECKER`. Kiểm ở controller hoặc service bằng `@PreAuthorize("hasRole('CHECKER')")`.
- **Quyền sở hữu** (chống IDOR, T08) phải kiểm ở **service**, vì service được gọi từ nhiều nơi. Mẫu:
  ```java
  Account account = accounts.findByNumber(number)
          .filter(a -> currentUser.canAccess(a))
          .orElseThrow(() -> new AccountNotFoundException(number));   // 404, không phải 403
  ```
  Trả 404 để kẻ dò không biết số tài khoản đó có tồn tại hay không.
- Test bắt buộc: với mỗi API có `{id}` trên URL, có một test "user khác gọi thì nhận 404".

### 4.3. Lưu mật khẩu
- Dùng hàm băm chậm và có salt: **BCrypt** (mặc định của Spring Security qua `DelegatingPasswordEncoder`), hoặc **Argon2**.
- Không bao giờ dùng MD5 hay SHA-256 đơn thuần cho mật khẩu: quá nhanh, dò hàng tỷ lần mỗi giây.
- Thông báo lỗi đăng nhập luôn chung chung: "Sai tên đăng nhập hoặc mật khẩu". Không nói rõ sai cái nào.
- Đếm sai bằng `login:fail:{username}` TTL 15 phút (F6).

### 4.4. OTP và maker-checker (T09)
- OTP 6 số sinh bằng `SecureRandom`, lưu **bản băm** ở Redis `otp:{transferId}` TTL 5 phút, tối đa 5 lần nhập sai, dùng xong xóa ngay.
- OTP gắn với **đúng một lệnh**: số tiền và người nhận đã chốt lúc tạo lệnh, OTP không dùng cho lệnh khác được.
- Maker-checker:
  - Người duyệt phải có vai trò CHECKER **và khác** người lập lệnh.
  - Kiểm lại số dư và hạn mức lúc duyệt.
  - Hai người duyệt cùng lúc thì chỉ một người thành công: khóa dòng hoặc `@Version`.
- Nếu Redis chết thì **từ chối** lệnh cần OTP (fail-closed), khác với rate limit.

### 4.5. Idempotency (T05)
- Header `Idempotency-Key` bắt buộc với mọi lệnh làm thay đổi tiền.
- Hai lớp chặn: Redis `idem:{userId}:{key}` và unique index ở MySQL (chi tiết ở [04](04-redis-va-cache.md#f4-idempotency-key)).
- Gắn key với user: người khác đoán được key cũng không đọc được kết quả của mình.

### 4.6. Chống phát lại cho API đối tác (T14)
- Đối tác ký `HMAC-SHA256(secret, method + path + timestamp + nonce + sha256(body))` và gửi trong header.
- Server kiểm:
  1. Chữ ký đúng. So sánh bằng hàm thời gian hằng (`MessageDigest.isEqual`) để không lộ thông tin qua thời gian phản hồi.
  2. `timestamp` lệch không quá 5 phút.
  3. `nonce` chưa từng thấy. Lưu Redis với TTL bằng cửa sổ thời gian.
- Kết hợp **mTLS**: hai bên cùng trình chứng chỉ, chỉ đối tác có chứng chỉ hợp lệ mới mở được kết nối.

### 4.7. Mã hóa
- **Khi truyền**: mọi kết nối bên ngoài dùng TLS 1.2 trở lên. Bên trong cụm, cân nhắc TLS giữa app và DB. Với Napas thì mTLS.
- **Khi lưu**:
  - Cột nhạy cảm (CCCD) mã hóa ở tầng ứng dụng bằng AES-GCM, khóa lấy từ kho bí mật.
  - Để vẫn tìm được theo CCCD, lưu thêm một cột băm có khóa (HMAC) và đặt unique index trên cột đó.
  - Mã hóa ổ đĩa của DB là lớp bổ sung, không thay thế được.

### 4.8. Che dữ liệu trong log (T13)
- Không log: mật khẩu, token, OTP, CCCD đầy đủ, số thẻ, toàn bộ body của request.
- Che theo mẫu `0791******34` ngay trong `toString()` của DTO, hoặc bằng bộ lọc của logback.
- Có test: chạy luồng mở khách hàng rồi đọc log bằng một appender giả, khẳng định không có CCCD đầy đủ.
- Sự kiện Kafka và index Elasticsearch cũng tuân theo luật này.

### 4.9. Quản lý bí mật
- Máy cá nhân: file `.env` (đã chặn trong `.gitignore`). Repo chỉ có `.env.example` với giá trị mẫu.
- Server: biến môi trường do hệ thống triển khai đưa vào. GĐ5: HashiCorp Vault hoặc kho bí mật của nhà cung cấp cloud.
- Lỡ commit bí mật: coi như đã lộ, **đổi ngay**. Xóa khỏi lịch sử git không đủ, vì repo công khai có thể đã bị sao chép.
- Bật GitHub secret scanning cho repo.

### 4.10. Audit log
- Ghi: ai (user, vai trò, IP), làm gì, trên đối tượng nào, lúc nào, kết quả, `requestId`.
- Chỉ thêm, không sửa, không xóa: user DB của app không có quyền UPDATE/DELETE trên bảng audit. Muốn chặt hơn thì nối chuỗi băm (mỗi dòng chứa băm của dòng trước) để phát hiện chỉnh sửa.
- GĐ5 ghi audit qua sự kiện ([05](05-event-driven.md)).

### 4.11. Thư viện và cấu hình web
- Quét thư viện có lỗ hổng: OWASP Dependency-Check (plugin Maven) hoặc Dependabot của GitHub. Chạy trong CI.
- **CORS**: chỉ cho phép đúng domain của app client, không dùng `*` khi có cookie hoặc thông tin xác thực.
- **Security headers**: Spring Security mặc định thêm `X-Content-Type-Options`, `X-Frame-Options`, `Cache-Control`. Thêm `Strict-Transport-Security` khi chạy HTTPS.
- **Giới hạn kích thước**: `server.tomcat.max-swallow-size`, `spring.servlet.multipart.max-file-size`, giới hạn độ dài trường bằng `@Size`. Đặt `size` phân trang tối đa.
- Lỗi trả ProblemDetail, không lộ stack trace hay câu SQL.

### 4.12. F1 – SQL, lỗi hiển thị trên HTML và dữ liệu khách hàng

Theo dõi một lần khóa hồ sơ từ lúc nhận mã CIF đến lúc hiển thị kết quả.

| Điểm kiểm tra | Cách áp dụng |
|---|---|
| Truy vấn MySQL | Dùng lại `CustomerService.get(cifNo)` và `findByCifNo(cifNo)`. Với truy vấn tự viết, truyền giá trị bằng tham số. Nếu cho chọn cột sắp xếp, ánh xạ từ danh sách cột cho phép. |
| Lỗi SQL | Chỉ chuyển lỗi ràng buộc đã nhận diện sang lỗi nghiệp vụ, ví dụ CCCD trùng trả 409. Lỗi DB bất ngờ trả 500 với thông báo chung. Dùng `X-Request-Id` để tra log. Giữ SQL, tên bảng, thông tin kết nối và stack trace bên ngoài phản hồi JSON lẫn trang HTML. |
| Giao diện HTML sau này | Xem họ tên, mã CIF và cả `detail` trả từ API là dữ liệu do người dùng có thể tác động. Dùng `textContent` cho nội dung văn bản hoặc cơ chế escape của template. Tránh gán trực tiếp vào `innerHTML`. |
| Quyền và dữ liệu | Nhận mã CIF và trạng thái đích trong body. Kiểm quyền ở máy chủ theo mã CIF. Entity quyết định trạng thái mới, service cấp giờ từ `Clock`. Trả `CustomerResponse` để che CCCD. Khi làm F6, giới hạn thao tác cho TELLER và kiểm quyền với hồ sơ được chọn. |

**Cách tự kiểm**

- Chạy `CustomerApiTest` để kiểm lỗi trùng CCCD, che dữ liệu và tìm ký tự `%` theo nghĩa đen. Trường hợp `%` kiểm cách xử lý wildcard trong LIKE.
- Chạy `ApiSecurityTest` để kiểm HTTP 500 và nội dung phản hồi chung khi có lỗi nội bộ giả lập. Khi bổ sung test lỗi DB, dùng lỗi giả trong môi trường test và kiểm cả JSON lẫn log để phát hiện dữ liệu nhạy cảm.
- Nếu Postman nhận HTML, kiểm URL, cổng và `Content-Type`. Với API MiniBank, gửi `Accept: application/problem+json, application/json`. Nếu có proxy, kiểm tra tầng nào đã tạo trang lỗi.

**Giới hạn hiện tại.** MiniBank chỉ có API. JWT tắt mặc định trong Compose local. Bộ xử lý lỗi bất ngờ vẫn ghi stack trace vào log máy chủ, nên cần rà lại nội dung log khi thêm exception SQL mới. Việc đổi tên key JSON chỉ định hình dữ liệu trả về. Quyền truy cập được kiểm tra riêng.

Tham khảo OWASP về [truy vấn tham số hóa](https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html), [hiển thị dữ liệu trên HTML](https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Scripting_Prevention_Cheat_Sheet.html) và [xử lý lỗi](https://cheatsheetseries.owasp.org/cheatsheets/Error_Handling_Cheat_Sheet.html).

## 5. Cách làm từng bước

### Đã có từ khung và F0
- DTO request và response tách khỏi entity (API3).
- Rate limit (API4), actuator chỉ mở `health` (API8), ProblemDetail (API8).
- `.env` không commit, MySQL và Redis chỉ mở trên `127.0.0.1`.

### F6 (GĐ2)
1. Thêm `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server`.
2. `SecurityFilterChain`:
   - Không dùng session (`STATELESS`).
   - Tắt CSRF cho API thuần token. Ghi rõ lý do: không dùng cookie.
   - `/api/v1/auth/**` mở; còn lại cần xác thực.
3. `JwtService` ký và kiểm token. Khóa lấy từ `${JWT_SECRET}`.
4. Kiểm quyền sở hữu trong từng service. Viết test IDOR cho từng API.
5. Đăng xuất bằng Redis, đếm đăng nhập sai bằng Redis.
6. Rate limit đổi key sang `userId` khi đã đăng nhập.

### F7 (GĐ2)
OTP, maker-checker như mục 4.4, kèm test:
- Tự duyệt lệnh của mình → 403.
- Duyệt hai lần → 409.
- OTP sai 5 lần → lệnh bị hủy.

### GĐ5
1. Chuyển sang Keycloak.
2. Mã hóa cột CCCD.
3. HMAC + mTLS cho API đối tác.
4. Audit log qua sự kiện.
5. Dependency-Check trong CI.
6. Viết báo cáo bảo mật: rủi ro, cách xử lý, test chứng minh, phần chưa làm.

## 6. Lỗi hay gặp và đánh đổi
- Chỉ kiểm vai trò mà quên kiểm quyền sở hữu, chính là IDOR.
- Trả 403 cho tài khoản của người khác, lộ ra rằng số tài khoản đó tồn tại.
- Nhận entity trực tiếp từ request (mass assignment).
- JWT sống lâu (vài ngày) mà không có cách thu hồi.
- Log toàn bộ request hoặc response "để debug".
- Bí mật trong `application.yml`, hoặc trong ảnh Docker.
- Tự viết thuật toán mã hóa hay băm.
- OTP sinh bằng `Random`, không giới hạn số lần thử.
- Đánh đổi:
  - Bảo mật càng chặt thì trải nghiệm càng nhiều bước (OTP, đăng nhập lại).
  - Chọn ngưỡng (10 triệu cần OTP, 500 triệu cần duyệt) là quyết định nghiệp vụ, phải ghi lại.

## 7. Câu hỏi phỏng vấn
1. **IDOR là gì, sửa ở tầng nào?** Truy cập đối tượng của người khác bằng cách đổi id. Kiểm quyền sở hữu ở service, trả 404.
2. **JWT không thu hồi được thì đăng xuất thế nào?** Access token ngắn hạn, danh sách thu hồi theo `jti` ở Redis, refresh token lưu ở server và xoay vòng.
3. **Vì sao BCrypt mà không SHA-256?** BCrypt chậm có chủ đích và có salt, nên dò mật khẩu tốn kém.
4. **Chống gửi lại request cũ của đối tác?** HMAC trên nội dung, timestamp có cửa sổ, nonce lưu Redis, thêm mTLS.
5. **Maker-checker là gì, có lỗi đồng thời nào?** Một người lập, người khác duyệt. Hai người duyệt cùng lúc: dùng khóa dòng hoặc `@Version`.
6. **Dữ liệu nhạy cảm cần bảo vệ ở những đâu?** Khi truyền (TLS), khi lưu (mã hóa cột), trong log, trong sự kiện, trong index tìm kiếm, trong backup.
7. **Lỡ commit mật khẩu lên GitHub công khai thì làm gì?** Đổi mật khẩu ngay, rồi mới dọn lịch sử, bật secret scanning.
8. **CSRF có áp dụng với API dùng JWT trong header không?** Không, nếu không dùng cookie để xác thực. Dùng cookie thì phải chống CSRF.
9. **OWASP API Top 10 có những gì?** Kể được vài mục và ví dụ trong chính dự án (bảng mục 3).

## 8. Đọc thêm
- OWASP API Security Top 10: https://owasp.org/API-Security/
- OWASP Top 10: https://owasp.org/www-project-top-ten/
- OWASP ASVS (danh sách yêu cầu kiểm chứng bảo mật ứng dụng): https://owasp.org/www-project-application-security-verification-standard/
- OWASP Cheat Sheet Series (Authentication, Password Storage, JWT, Logging, REST Security): https://cheatsheetseries.owasp.org/
- Spring Security: https://docs.spring.io/spring-security/reference/
- OWASP Dependency-Check: https://owasp.org/www-project-dependency-check/
- Quy định của Ngân hàng Nhà nước, **nên đọc** bản gốc trên trang chính thức của NHNN hoặc Cổng thông tin văn bản pháp luật. Tài liệu này không diễn giải nội dung các thông tư:
  - Thông tư 09/2020/TT-NHNN (an toàn hệ thống thông tin trong hoạt động ngân hàng).
  - Thông tư 50/2024/TT-NHNN (an toàn, bảo mật cho dịch vụ trực tuyến trong ngành ngân hàng).
