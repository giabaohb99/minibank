# Quy ước 03: Thiết kế REST API

Áp dụng cho mọi API trong `spring-api/`. Đặc tả từng API nằm ở [02. Đặc tả](../02-dac-ta-api-spring.md). File này là luật chung.

## 1. Đường dẫn

- Dạng `/api/v<N>/<tài-nguyên-số-nhiều>/{id}/<tài-nguyên-con>`.
- Chữ thường, nhiều từ thì nối bằng gạch ngang: `/journal-entries`.
- Danh từ, không động từ: `POST /transfers`, không phải `POST /createTransfer`.
- Hành động không vừa với CRUD thì dùng danh từ con: `POST /accounts/{number}/freeze`, `POST /transfers/{id}/approve`.
- Định danh trên URL là **mã nghiệp vụ** (số tài khoản, CIF), không phải `id` nội bộ của database. Lộ `id` tự tăng thì người ngoài đoán được số lượng và dò lần lượt.
- Không lồng quá 2 cấp. `/customers/{cif}/accounts` thì được, `/customers/{cif}/accounts/{number}/transfers/{id}` thì không.

## 2. Phương thức và mã trả về

| Việc | Method | Thành công | Ghi chú |
|---|---|---|---|
| Tạo | `POST` | `201` + header `Location` | Body là tài nguyên vừa tạo |
| Đọc một | `GET` | `200` | |
| Đọc danh sách | `GET` | `200` | Luôn phân trang |
| Sửa toàn bộ | `PUT` | `200` | Ít dùng trong ngân hàng |
| Sửa một phần | `PATCH` | `200` | |
| Hành động | `POST` | `200`, hoặc `202` nếu chưa xong ngay | Ví dụ lệnh chờ OTP trả `202` |
| Xóa | `DELETE` | `204` | Dữ liệu tiền không xóa, chỉ đổi trạng thái |

Lỗi: xem bảng ở [đặc tả mục 5](../02-dac-ta-api-spring.md#5-quy-ước-chung-cho-mọi-api). Hai chỗ hay nhầm:
- `400` là dữ liệu sai **định dạng** (thiếu trường, sai kiểu). `422` là định dạng đúng nhưng sai **luật nghiệp vụ** (số dư không đủ).
- Khách xem tài nguyên không phải của mình thì trả `404`, không trả `403`. Trả `403` là xác nhận tài nguyên đó có tồn tại.

## 3. Dữ liệu gửi và nhận

- JSON, tên trường `snake_case` cho **cả request lẫn response**: `full_name`, `cif_no`, `total_elements`. Code Java vẫn đặt `camelCase` (`fullName`); Jackson tự đổi nhờ `spring.jackson.property-naming-strategy: SNAKE_CASE` trong `application.yml`, không gắn `@JsonProperty` từng field. Tên field trong `errors` của lỗi 400 cũng là `snake_case`, đúng tên client đã gửi. Gửi `camelCase` thì field bị bỏ qua và bị báo thiếu.
- Tiền là **số**, không phải chuỗi, tối đa 2 chữ số thập phân: `"amount": 1500000.00`. Server đọc vào `BigDecimal`.
- Thời điểm trả dạng chuỗi `dd/MM/yyyy HH:mm:ss` theo giờ Việt Nam (`Asia/Ho_Chi_Minh`, UTC+7), tên trường `time_<quá khứ phân từ>`: `"time_created": "16/12/2026 23:07:13"`. Tên và định dạng đặt một chỗ ở `shared/web/ApiTime`. Ngày nghiệp vụ dạng `dd/MM/yyyy`. Chuỗi này chỉ để hiển thị: con trỏ phân trang và payload sự kiện dùng số micro giây epoch. Xem [ADR-0007](../adr/0007-thoi-gian-epoch-micro-va-gio-viet-nam.md).
- Enum trả bằng tên: `"status": "FROZEN"`.
- Không trả entity ra ngoài. Luôn đổi sang `...Response` để không lộ cột nội bộ (`version`, `password_hash`) và để đổi DB không làm vỡ API.
- Không nhận entity vào. Luôn nhận `...Request` chỉ chứa trường được phép gửi, tránh lỗi "mass assignment": khách tự gửi `"balance": 1000000000` mà server nhận luôn.
- Dữ liệu nhạy cảm che trước khi trả: CCCD `0791******34`, số điện thoại `090****567`.

## 4. Lỗi

Mọi lỗi theo ProblemDetail (RFC 9457), do `GlobalExceptionHandler` sinh ra:

```json
{
  "type": "about:blank",
  "title": "Số dư không đủ",
  "status": 422,
  "detail": "Tài khoản 100000001 còn 500.000, cần 1.002.200 (gồm phí 2.200)",
  "instance": "/api/v1/transfers",
  "errors": { "amount": "Số tiền phải lớn hơn 0" }
}
```

- `errors` chỉ có khi lỗi `400` do validate, map tên trường → thông báo.
- Không trả stack trace, câu SQL, tên class ra ngoài.
- Mọi phản hồi, kể cả lỗi, có `X-Request-Id`. Người dùng báo lỗi kèm mã này thì tra được log.

## 5. Phân trang

- Danh sách nhỏ, ít thay đổi: `?page=0&size=20`, trả kèm `total_elements`.
- Danh sách lớn, liên tục thêm mới (sao kê, lịch sử giao dịch): phân trang theo con trỏ `?size=50&cursor=<chuỗi mờ>`, trả `nextCursor`. Lý do ở [thiết kế 03, mục dữ liệu lớn](../thiet-ke/03-co-so-du-lieu.md#8-khi-dữ-liệu-lớn).
- `size` có trần (ví dụ 100). Không cho client lấy cả bảng.

## 6. Idempotency

- Mọi `POST` làm thay đổi tiền bắt buộc có header `Idempotency-Key` (UUID do client sinh).
- Gửi lại cùng key và cùng body thì trả lại đúng kết quả lần đầu, cùng mã trả về.
- Cùng key nhưng body khác thì trả `422`.
- Lệnh lần đầu còn đang chạy thì trả `409`.
- Cách cài đặt: [thiết kế 04, Redis](../thiet-ke/04-redis-va-cache.md) và [đặc tả F4](../02-dac-ta-api-spring.md#f4-chuyển-tiền-nội-bộ).

## 7. Header dùng trong MiniBank

| Header | Chiều | Ý nghĩa |
|---|---|---|
| `Authorization: Bearer <jwt>` | vào | Xác thực (từ F6) |
| `Idempotency-Key` | vào | Chống xử lý 2 lần |
| `X-Request-Id` | vào/ra | Mã truy vết. Client gửi thì dùng lại, không gửi thì server sinh |
| `Location` | ra | Địa chỉ tài nguyên vừa tạo |
| `RateLimit-Limit`, `RateLimit-Remaining`, `Retry-After` | ra | Rate limit |

## 8. Phiên bản

- Phiên bản nằm trên đường dẫn: `/api/v1`.
- Thay đổi **không phá vỡ** thì giữ `v1`: thêm trường mới, thêm API mới, thêm giá trị enum (client phải chịu được giá trị lạ).
- Thay đổi **phá vỡ** thì ra `v2` và chạy song song một thời gian: đổi tên trường, bỏ trường, đổi kiểu, đổi nghĩa.

## 9. Tài liệu API

- Swagger UI tự sinh ở `/swagger-ui.html`. Controller có `@Operation(summary = ...)` khi tên hàm chưa đủ rõ.
- Mỗi API có ít nhất một request trong collection Postman (`spring-api/postman/`), kèm tab Tests kiểm mã trả về.

## 10. Đọc thêm

- RFC 9457, Problem Details for HTTP APIs: https://www.rfc-editor.org/rfc/rfc9457
- Microsoft REST API Guidelines: https://github.com/microsoft/api-guidelines
- Zalando RESTful API Guidelines: https://opensource.zalando.com/restful-api-guidelines/
- Stripe API docs, phần Idempotent requests: mẫu chuẩn cho idempotency key
