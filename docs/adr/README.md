# Sổ quyết định thiết kế (ADR)

ADR (Architecture Decision Record) ghi lại mỗi quyết định quan trọng: bối cảnh lúc đó, đã chọn gì, vì sao, và phải đánh đổi gì.

Khi phỏng vấn bị hỏi "tại sao anh làm vậy", câu trả lời nằm sẵn ở đây.

## Cách viết
- Mỗi quyết định là một file `NNNN-ten-ngan.md`, đánh số tăng dần, không đánh lại số.
- Sao chép từ [mẫu](0000-mau.md).
- Quyết định đổi ý thì không xóa ADR cũ. Viết ADR mới, rồi ghi ở ADR cũ "Đã thay bằng ADR-NNNN".

## Danh sách

| Số | Quyết định | Trạng thái |
|---|---|---|
| [0001](0001-hoc-qua-du-an-minibank.md) | Học Java qua một dự án ngân hàng giả lập | Đã chấp nhận |
| [0002](0002-java-21-va-maven.md) | Dùng Java 21 và Maven | Đã chấp nhận |
| [0003](0003-gd1-java-thuan-truoc-spring.md) | Học Java thuần trước khi dùng Spring | Đã thay bằng ADR-0004 |
| [0004](0004-vao-spring-som.md) | Vào Spring Boot sớm, học Java core xen kẽ theo chức năng | Đã chấp nhận |
| [0005](0005-mysql-thay-postgres.md) | Dùng MySQL thay Postgres, thêm Redis ngay từ GĐ2 | Đã chấp nhận |
| [0006](0006-rate-limit-redis-fail-open.md) | Rate limit đếm bằng Redis, Redis chết thì cho qua | Đã chấp nhận |
| [0007](0007-thoi-gian-epoch-micro-va-gio-viet-nam.md) | Lưu thời điểm bằng micro giây epoch, API trả giờ Việt Nam | Đã chấp nhận |
