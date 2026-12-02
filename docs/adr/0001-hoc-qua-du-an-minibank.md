# ADR-0001: Học Java qua một dự án ngân hàng giả lập

- Ngày: 02/12/2026
- Trạng thái: Đã chấp nhận

## Bối cảnh
Mục tiêu là xin việc Java backend remote, ưu tiên ngân hàng và fintech. Hiện đã có khoảng 4 năm làm backend bằng Python FastAPI và PHP Slim. Phỏng vấn bây giờ ít vòng coding thuật toán, chủ yếu hỏi lý thuyết, cho làm một module, hoặc đưa một repo để tối ưu rồi viết báo cáo.

## Các lựa chọn
1. Học theo khóa học hoặc danh sách chủ đề. Ưu: có hệ thống. Nhược: kiến thức rời rạc, không có sản phẩm để đưa vào CV.
2. Học qua một dự án nghiệp vụ thật, làm lớn dần qua từng giai đoạn. Ưu: mỗi kiến thức gắn với một tình huống có thật, cuối cùng có repo để làm portfolio. Nhược: phải tự thiết kế bài toán.

## Quyết định
Chọn cách 2: làm dự án MiniBank. Mỗi tình huống nghiệp vụ được viết thành test đỏ trước, sau đó mới code cho xanh.

## Hệ quả
- Có repo, báo cáo và ADR để đưa vào CV.
- Kiến thức ngân hàng (bút toán kép, đối soát, maker-checker) trở thành điểm cộng khi ứng tuyển.
- Rủi ro là chỉ đọc code mà không tự viết. Cách chặn: phần nghiệp vụ người học phải tự viết.
