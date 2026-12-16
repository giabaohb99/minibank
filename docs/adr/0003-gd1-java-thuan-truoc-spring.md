# ADR-0003: Học Java thuần trước khi dùng Spring

- Ngày: 02/12/2026
- Trạng thái: Đã thay bằng [ADR-0004](0004-vao-spring-som.md)

## Bối cảnh
Spring Boot làm hộ rất nhiều thứ qua annotation. Nếu vào thẳng Spring thì làm được API nhưng không hiểu Java bên dưới, trong khi phỏng vấn lại hay hỏi Java core: heap/stack, String pool, `equals`/`hashCode`, đa luồng.

## Các lựa chọn
1. Vào thẳng Spring Boot. Ưu: nhanh ra API. Nhược: hổng Java core, Spring trở thành "phép màu".
2. Một giai đoạn ngắn viết Java thuần: lõi ngân hàng lưu trong bộ nhớ, chạy dòng lệnh. Sau đó đưa đúng phần lõi này lên Spring.

## Quyết định
Chọn cách 2. Giai đoạn này giữ ngắn và chỉ học đúng phần nền.

## Hệ quả
- Interface `AccountRepository` viết ở GĐ1, sang GĐ2 chỉ cần thay bản cài đặt bằng JPA. Đây là ví dụ thực tế cho giá trị của lập trình theo interface.
- Mất thêm vài tuần ở đầu, bù lại GĐ2 sẽ nhanh hơn vì đã hiểu Spring đang làm hộ những gì.
