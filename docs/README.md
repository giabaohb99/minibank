# Tài liệu MiniBank

Thư mục này là toàn bộ tài liệu học của dự án, đọc theo thứ tự dưới đây.

| Tài liệu | Nội dung |
|---|---|
| [00. Mục tiêu và lộ trình](00-muc-tieu-va-lo-trinh.md) | Học để làm gì, cuối cùng có gì, 6 giai đoạn, checkpoint, phỏng vấn giả lập |
| [01. Mô tả bài toán](01-mo-ta-bai-toan.md) | Ngân hàng MiniBank gồm những gì, 10 module, kiến trúc, 14 tình huống |
| [Tiến độ](tien-do.md) | Đang ở đâu, đã qua checkpoint nào |
| [Giáo án](giao-an/) | Bài học chi tiết cho từng giai đoạn |
| [ADR](adr/README.md) | Sổ quyết định thiết kế: chọn gì, vì sao, đánh đổi gì |
| [Phỏng vấn giả lập](phong-van/README.md) | Cách chấm và kết quả từng lần |

## Quy ước

- Tài liệu học viết bằng tiếng Việt. README ở thư mục gốc viết bằng tiếng Anh để đưa vào portfolio.
- Mỗi bài học có nhịp: **Hiểu, Làm, Kiểm, Hỏi**.
- Mỗi bài giảng mở đầu bằng **Tóm tắt bài** gồm 2 bảng: **Kiến thức cốt lõi** (ý nào, đọc ở mục nào, thực hành ở mục nào) và **Output cần có** (nộp gì, kiểm bằng cách nào). Đọc tóm tắt trước, rồi mới làm.
- Mỗi việc trong bài đều ghi rõ **làm gì** và **cách làm từng bước**, có lệnh chạy được ngay. Phần Claude làm sẵn (cài đặt, dựng khung) cũng phải ghi lại cách làm, để tự làm lại được trên máy khác.
- Mỗi quyết định thiết kế quan trọng có một ADR.
- Không bao giờ commit khóa, mật khẩu, file `.env`.
