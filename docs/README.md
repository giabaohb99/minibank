# Tài liệu MiniBank

Thư mục này là toàn bộ tài liệu học của dự án, đọc theo thứ tự dưới đây.

| Tài liệu | Nội dung |
|---|---|
| [00. Mục tiêu và lộ trình](00-muc-tieu-va-lo-trinh.md) | Học để làm gì, cuối cùng có gì, 6 giai đoạn, checkpoint, phỏng vấn giả lập |
| [01. Mô tả bài toán](01-mo-ta-bai-toan.md) | Ngân hàng MiniBank gồm những gì, 10 module, kiến trúc, 14 tình huống |
| [02. Đặc tả API Spring](02-dac-ta-api-spring.md) | 9 chức năng F0-F8 làm trên `spring-api/`: MySQL, Redis, API, luật, cách làm, ca kiểm Postman |
| [03. Lộ trình kỹ thuật](03-lo-trinh-ky-thuat.md) | Bản đồ kiến thức đầy đủ theo giai đoạn: chủ đề, làm ở đâu, nguồn tham khảo (sách, khóa học, repo mẫu) |
| [Thiết kế hệ thống](thiet-ke/README.md) | 8 tài liệu: kiến trúc, middleware, database, Redis, event-driven, Elasticsearch, bảo mật, vận hành |
| [Quy ước](quy-uoc/README.md) | Luật đặt tên code và DB, chọn kiểu dữ liệu, thiết kế API, git, viết test |
| [Tiến độ](tien-do.md) | Đang ở đâu, đã qua checkpoint nào |
| [Giáo án](giao-an/) | Bài học chi tiết cho từng giai đoạn |
| [ADR](adr/README.md) | Sổ quyết định thiết kế: chọn gì, vì sao, đánh đổi gì |
| [Phỏng vấn giả lập](phong-van/README.md) | Cách chấm và kết quả từng lần |

## Quy ước

- Tài liệu học viết bằng tiếng Việt. README ở thư mục gốc viết bằng tiếng Anh để đưa vào portfolio.
- Mỗi bài học có nhịp: **Hiểu, Làm, Kiểm, Hỏi**.
- Mỗi bài giảng viết theo khung giáo trình: **A. Trước khi học** (đầu vào, kiến thức nền, output) → **B. Lý thuyết** → **C. Thực hành** → **D. Tự kiểm tra** → **E. Nộp bài** → **Phụ lục** (môi trường, bảng lệnh, thuật ngữ). Cần tra gì về bài nào thì tìm ngay trong bài đó. Mẫu chuẩn là [Bài 0](giao-an/gd1/bai-00-java-chay-nhu-the-nao.md).
- Mỗi việc trong bài đều ghi rõ **làm gì** và **cách làm từng bước**, có lệnh chạy được ngay. Phần Claude làm sẵn (cài đặt, dựng khung) cũng phải ghi lại cách làm, để tự làm lại được trên máy khác.
- Mỗi quyết định thiết kế quan trọng có một ADR.
- Không bao giờ commit khóa, mật khẩu, file `.env`.
