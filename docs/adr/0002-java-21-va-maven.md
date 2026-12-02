# ADR-0002: Dùng Java 21 và Maven

- Ngày: 02/12/2026
- Trạng thái: Đã chấp nhận

## Bối cảnh
Cần chọn phiên bản Java và công cụ build cho toàn bộ dự án.

## Các lựa chọn
1. Java 17 hoặc Java 21 (cả hai đều là bản LTS, hỗ trợ dài hạn). Java 21 có virtual threads, record pattern và switch pattern. Ngân hàng hiện vẫn dùng nhiều Java 17, nhưng phần lớn kiến thức dùng được cho cả hai.
2. Maven hoặc Gradle. Maven phổ biến hơn trong môi trường doanh nghiệp và ngân hàng ở VN. Gradle linh hoạt hơn nhưng khó đọc hơn với người mới.

## Quyết định
Dùng Java 21 (bản Eclipse Temurin) và Maven. Có kèm Maven wrapper (`mvnw`) để không cần cài Maven riêng.

## Hệ quả
- Dùng được virtual threads ở GĐ3 để so sánh với thread pool truyền thống.
- Khi phỏng vấn cần nói được điểm khác nhau giữa Java 17 và Java 21.
