# ADR-0005: Dùng MySQL thay Postgres, thêm Redis ngay từ GĐ2

- Ngày: 16/12/2026
- Trạng thái: Đã chấp nhận.

## Bối cảnh
[Mô tả bài toán](../01-mo-ta-bai-toan.md) chọn Postgres, Redis để đến GĐ3. Anh muốn dùng MySQL và có Redis ngay để làm một chức năng sát thực tế.

## Các lựa chọn
1. Postgres. Ưu: tính năng SQL mạnh, nhiều dự án mẫu Spring dùng. Nhược: anh chưa quen.
2. MySQL 8.4 (InnoDB). Ưu: nhiều công ty fintech và thương mại điện tử ở Việt Nam dùng, anh đã quen. Nhược: một số khác biệt cần học thêm (isolation mặc định, gap lock).
3. Oracle. Ưu: ngân hàng Việt Nam dùng nhiều. Nhược: nặng, khó chạy trên máy cá nhân. Vẫn giữ một bài làm với Oracle như kế hoạch cũ.

## Quyết định
Chọn MySQL 8.4 làm database chính. Thêm Redis 7 từ F0 cho 5 việc: rate limit, idempotency key, OTP, cache biểu phí, thu hồi token. Cả hai chạy bằng Docker Compose, test dùng Testcontainers.

## Hệ quả
- Phải nắm khác biệt quan trọng khi phỏng vấn:
  - MySQL mặc định REPEATABLE READ, có gap lock và next-key lock.
  - Postgres mặc định READ COMMITTED.
- Flyway cần thêm `flyway-mysql`. Kiểu dữ liệu tiền là `DECIMAL(19,2)`.
- Redis chỉ giữ dữ liệu mất cũng không sai tiền. Số dư và sổ cái luôn ở MySQL. Idempotency có thêm unique index ở MySQL làm chốt cuối.
- GĐ3 không còn phần "học Redis từ đầu". GĐ3 tập trung vào khóa phân tán, đo tải và vận hành.
