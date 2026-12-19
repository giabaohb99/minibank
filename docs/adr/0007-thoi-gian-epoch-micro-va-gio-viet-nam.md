# ADR-0007: Lưu thời điểm bằng micro giây epoch, API trả giờ Việt Nam

- Ngày: 19/12/2026
- Trạng thái: Đã chấp nhận.

## Bối cảnh
Quy ước ban đầu ghi: cột thời điểm là `DATETIME(6)` lưu UTC, API trả chuỗi ISO-8601 UTC (`2026-12-16T03:03:17.345Z`). Ngày 16/12/2026, migration V3 và V4 đã đổi `accounts` và `customers` sang `BIGINT` micro giây. API cũng đổi sang trả `time_created`/`time_updated` theo giờ Việt Nam. Code và quy ước lệch nhau, nên cần chốt một cách cho cả dự án.

## Các lựa chọn
1. **Giữ `DATETIME(6)` UTC và trả ISO-8601.** Ưu: đọc thẳng trong SQL, dùng được hàm ngày của MySQL, đúng chuẩn chung của API. Nhược: kết quả phụ thuộc cấu hình múi giờ của driver JDBC và của server. Cấu hình sai thì lệch 7 tiếng mà không báo lỗi.
2. **`BIGINT` micro giây epoch trong DB, API trả giờ Việt Nam dạng `dd/MM/yyyy HH:mm:ss`.** Ưu: một con số không có múi giờ nên không lệch được; so sánh, sắp xếp và index nhanh; không vướng mốc năm 2038; giao dịch viên đọc được giờ ngay. Nhược: đọc DB bằng tay phải đổi số ra ngày; chuỗi trả về không ghi múi giờ và bỏ phần lẻ của giây.
3. **`BIGINT` trong DB, API vẫn trả ISO-8601.** Ưu: máy đọc dễ. Nhược: mỗi màn hình phải tự đổi sang giờ Việt Nam.

## Quyết định
Chọn cách 2, theo code hiện có.

| Chỗ | Quy tắc | Ví dụ |
|---|---|---|
| Cột DB | `BIGINT NOT NULL`, số micro giây tính từ `1970-01-01 00:00:00 UTC`. Tên cột là `<động từ quá khứ>_at_epoch_us` | `created_at_epoch_us`, `approved_at_epoch_us` |
| Java | Field kiểu `Instant`, gắn `@Convert(converter = EpochMicrosConverter.class)`. Giờ hiện tại lấy từ bean `Clock`. | `Customer.createdAt` |
| JSON trả về | Chuỗi `dd/MM/yyyy HH:mm:ss`, giờ `Asia/Ho_Chi_Minh` (UTC+7). Tên trường là `time_<quá khứ phân từ>`. Tên trường và định dạng đặt một chỗ trong `shared/web/ApiTime`. | `"time_created": "16/12/2026 23:07:13"` |
| Ngày nghiệp vụ (ngày hạch toán, ngày đáo hạn) | DB dùng `DATE`, Java dùng `LocalDate`, JSON dạng `dd/MM/yyyy` | `"value_date": "16/12/2026"` |
| Dữ liệu cho máy đọc (payload sự kiện, con trỏ phân trang) | Số micro giây epoch, không dùng chuỗi hiển thị | `"occurred_at_epoch_us": 1797437233048612` |

## Hệ quả
- Cột cũ đã đổi ở V3 (`accounts`) và V4 (`customers`). Bảng mới viết `BIGINT` ngay từ đầu.
- Đọc bằng tay trong MySQL: `SELECT CONVERT_TZ(FROM_UNIXTIME(created_at_epoch_us / 1000000), '+00:00', '+07:00') FROM customers;`. Container MySQL chạy `TZ: UTC`.
- Không bọc hàm ngày quanh cột thời điểm. Muốn lọc "ngày 16/12/2026 theo giờ VN": tính hai mốc ở Java (`LocalDate.atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh"))`), đổi ra micro giây rồi so `>=` và `<`. Partition chia theo các mốc số tính cùng cách.
- Chuỗi trong API chỉ để hiển thị. Không dùng nó để so sánh, sắp xếp hay làm con trỏ, vì đã mất phần lẻ của giây và không ghi múi giờ. Client ở múi giờ khác phải tự biết đây là giờ Việt Nam.
- Nếu sau này có đối tác cần máy đọc thời điểm qua API, thêm trường số `*_epoch_us` bên cạnh, không đổi định dạng chuỗi.
- Hibernate vẫn giữ `jdbc.time_zone: UTC`, phòng khi về sau có cột `DATETIME`.
- Test có kiểm định dạng và múi giờ: `CustomerApiTest.mapsBothCustomerTimesAcrossVietnamMidnight` (đặt thẳng số micro giây trong DB rồi kiểm chuỗi giờ VN).
