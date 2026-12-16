# Thiết kế hệ thống MiniBank

Mỗi tài liệu theo cùng một khung: **Vì sao cần → Khái niệm cốt lõi → Áp dụng vào MiniBank → Cách làm từng bước → Lỗi hay gặp → Câu hỏi phỏng vấn → Đọc thêm.**

Đọc theo thứ tự 01 → 03 trước khi làm F1-F5. Các tài liệu 04-08 đọc khi tới chức năng hoặc giai đoạn tương ứng.

| # | Tài liệu | Trả lời câu hỏi | Dùng khi |
|---|---|---|---|
| 01 | [Kiến trúc tổng thể](01-kien-truc-tong-the.md) | Hệ thống gồm những khối nào, request đi đường nào, khi nào tách service | Ngay bây giờ |
| 02 | [Tầng middleware](02-tang-middleware.md) | Filter, interceptor, xử lý lỗi, rate limit: chạy ở đâu, thứ tự nào, thêm cái mới thế nào | F0, F6 |
| 03 | [Cơ sở dữ liệu](03-co-so-du-lieu.md) | Transaction và commit, isolation, khóa, deadlock, index, sổ cái, dữ liệu lớn | F1-F5 |
| 04 | [Redis và cache](04-redis-va-cache.md) | Redis làm 5 việc gì, cache thế nào cho đúng, khóa phân tán | F0, F4, F7, F8 |
| 05 | [Event-driven](05-event-driven.md) | Sự kiện, Outbox, Kafka, consumer idempotent, DLQ, Saga | GĐ2 (sự kiện nội bộ), GĐ4 |
| 06 | [Elasticsearch và tìm kiếm](06-elasticsearch-va-tim-kiem.md) | Khi nào cần ES, đồng bộ từ MySQL, tìm tiếng Việt, ELK cho log | GĐ4 |
| 07 | [Bảo mật](07-bao-mat.md) | OWASP API Top 10, JWT, IDOR, OTP, maker-checker, chống phát lại, quản lý bí mật | F6, F7, GĐ5 |
| 08 | [Quan sát và vận hành](08-quan-sat-va-van-hanh.md) | Log, metric, trace, health, Docker, CI, k6, sao lưu | GĐ3 |

Liên quan:
- [Quy ước](../quy-uoc/README.md): luật đặt tên code, DB, API, git, test.
- [ADR](../adr/README.md): vì sao chọn cách này mà không chọn cách khác.
- [Đặc tả F0-F8](../02-dac-ta-api-spring.md): làm cụ thể cái gì.
- [Lộ trình kỹ thuật](../03-lo-trinh-ky-thuat.md): học gì, theo thứ tự nào, tham khảo khóa học nào.
