# ADR-0004: Vào Spring Boot sớm, học Java core xen kẽ theo chức năng

- Ngày: 16/12/2026
- Trạng thái: Đã chấp nhận. Thay cho [ADR-0003](0003-gd1-java-thuan-truoc-spring.md).

## Bối cảnh
Theo ADR-0003, GĐ1 học Java thuần trước. Đến 16/12 đã xong Bài 0-2, Bài 3 đang làm, còn 5 bài nữa mới sang Spring. Anh muốn làm ngay một API thật (MySQL, Redis, test bằng Postman) để thấy sản phẩm chạy và có cái đưa vào CV sớm. Khung `spring-api/` đã dựng xong và chạy được.

Rủi ro của ADR-0003 vẫn còn: vào Spring sớm dễ làm theo annotation mà không hiểu Java bên dưới, trong khi phỏng vấn hỏi Java core rất nhiều.

## Các lựa chọn
1. Giữ ADR-0003: học hết Bài 3-8 rồi mới sang Spring. Ưu: nền chắc. Nhược: lâu thấy sản phẩm, dễ nản.
2. Bỏ hẳn Java thuần, chỉ làm Spring. Ưu: nhanh. Nhược: hổng Java core, đúng rủi ro đã nêu.
3. Làm Spring theo từng chức năng, mỗi chức năng kéo theo một bài Java core mà nó cần.

## Quyết định
Chọn cách 3. Bảng ghép bài nằm ở [đặc tả](../02-dac-ta-api-spring.md#4-danh-sách-chức-năng):
- F1 ↔ Bài 4 Exception.
- F2 ↔ Bài 3 equals/hashCode.
- F3 ↔ Bài 6 Interface.
- F4 ↔ Bài 7 Đa luồng.
- F5 ↔ Bài 5 Collections/Stream.

Bài 8 (Stack, Queue, Linked list) học riêng vào cuối.

## Hệ quả
- `core-java/` giữ lại làm nơi luyện Java thuần cho các bài còn lại, không phát triển thêm nghiệp vụ ở đó.
- Checkpoint GĐ1 vẫn giữ phần lý thuyết (heap/stack, String pool, equals/hashCode, OOP) và vẫn phỏng vấn giả lập, nhưng làm song song với GĐ2.
- Cần để ý: khi Spring "làm hộ" một việc (transaction, inject, validate), phải ghi được nó làm hộ cái gì. Câu hỏi phỏng vấn cuối mỗi chức năng dùng để kiểm điều này.
