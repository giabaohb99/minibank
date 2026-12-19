# Tiến độ

Không đặt hạn thời gian. Qua checkpoint của giai đoạn nào thì sang giai đoạn sau.

| Giai đoạn | Trạng thái | Phỏng vấn giả lập |
|---|---|---|
| GĐ1. Java thuần | Đang học, xen kẽ với GĐ2 ([ADR-0004](adr/0004-vao-spring-som.md)) | Chưa |
| GĐ2. Spring Boot + Database | Đang làm | Chưa |
| GĐ3. Đồng thời, cache, vận hành | Chưa bắt đầu | Chưa |
| GĐ4. Hệ thống phân tán | Chưa bắt đầu | Chưa |
| GĐ5. Bảo mật chuyên sâu | Chưa bắt đầu | Chưa |
| GĐ6. Hoàn thiện và luyện phỏng vấn | Chưa bắt đầu | Chưa |

## GĐ1. Java thuần ([giáo án](giao-an/gd1-java-thuan.md))

- [x] Bài 0: Java chạy như thế nào ([bài giảng](giao-an/gd1/bai-00-java-chay-nhu-the-nao.md))
- [X] Bài 1: Biến, kiểu dữ liệu và tiền ([bài giảng](giao-an/gd1/bai-01-bien-kieu-du-lieu-va-tien.md))
- [X] Bài 2: Class, object, đóng gói và test đầu tiên ([bài giảng](giao-an/gd1/bai-02-class-object-dong-goi-va-test.md))
- [ ] Bài 3: Bộ nhớ, tham chiếu, String, equals/hashCode ([bài giảng](giao-an/gd1/bai-03-bo-nho-tham-chieu-string-equals.md)), đang làm
- [ ] Bài 4: Exception
- [ ] Bài 5: Collections, Generics, Stream
- [ ] Bài 6: Interface, kế thừa, đa hình
- [ ] Bài 7: Đa luồng, race condition, deadlock
- [ ] Bài 8: Stack, Queue, Linked list và ôn tập
- [ ] Checkpoint GĐ1
- [ ] Phỏng vấn giả lập GĐ1 (cần từ 7/10)

## GĐ2. Spring Boot + MySQL + Redis ([đặc tả](02-dac-ta-api-spring.md))

- [x] Khung `spring-api/`: cấu trúc module, filter mã request, rate limit, xử lý lỗi, 21 test
- [x] F0: Hạ tầng MySQL + Redis (Docker Compose, Testcontainers, rate limit Redis, Postman)
- [ ] F1: Khách hàng (CIF), kèm Bài 4 ([bài giảng](giao-an/gd2/f1-khach-hang.md)). F1.1 xong, còn bài tập F1.2
- [ ] F2: Tài khoản, kèm Bài 3
- [ ] F3: Sổ cái + nạp/rút tại quầy, kèm Bài 6
- [ ] F4: Chuyển tiền nội bộ, kèm Bài 7
- [ ] F5: Sao kê, kèm Bài 5
- [ ] F6: Đăng nhập và phân quyền
- [ ] F7: OTP và duyệt giao dịch lớn
- [ ] F8: Biểu phí có cache, rate limit theo user

## Nhật ký

| Ngày | Việc đã làm |
|---|---|
| 02/12/2026 | Chốt mục tiêu, mô tả bài toán, giáo án GĐ1. Tạo repo. |
| 02/12/2026 | Cài JDK 21, dựng khung Maven `core-java/`, soạn bài giảng Bài 0. |
| 02/12/2026 | viết bài Hello World, và học cách viết Hàm trong java thông qua `Main.Java` |
| 04/12/2026 | học viết Class, object , test, biến, kiểu dữ liệu, tiền |
| 16/12/2026 | Dựng khung `spring-api/` (Spring Boot 4.2). Đổi lộ trình: vào Spring sớm (ADR-0004), dùng MySQL + Redis (ADR-0005), viết đặc tả F0-F8. |
| 16/12/2026 | Xong F0: MySQL 8.4 + Redis 7.4 bằng Docker, rate limit Redis dùng chung (ADR-0006), 26 test trên DB thật. Viết bộ tài liệu thiết kế (8 file), quy ước (5 file), lộ trình kỹ thuật. |
| 16/12/2026 | F1 mẫu: module customer (tạo, xem, tìm không dấu, tra CCCD), chống trùng bằng unique index (test 10 request đồng thời), che CCCD cả response lẫn log. 43 test xanh, 6 test bài tập chờ làm. |
| 16/12/2026 | API chạy trong Compose với Watch. Thêm kiểm Bearer JWT tùy chọn, chuẩn hóa lỗi HTTP, dùng chung validation và thời gian. V3–V4 lưu micro giây vào BIGINT. Còn F1.1 và F1.2 để tự làm. |
| 16/12/2026 | F1.1 dùng một API với CIF và trạng thái đích trong body. |
| 19/12/2026 | JSON toàn API thống nhất `snake_case` cho cả request lẫn response (cấu hình Jackson chung), lỗi 400 báo tên field `snake_case`. Thêm `CLAUDE.md`. |
| 19/12/2026 | Chốt quy ước thời gian theo code: DB lưu micro giây epoch `BIGINT`, API trả giờ VN `dd/MM/yyyy HH:mm:ss` (ADR-0007). Sửa quy ước 01-03 và tài liệu thiết kế cho khớp. |
