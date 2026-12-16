# ADR-0006: Rate limit đếm bằng Redis, Redis chết thì cho qua (fail-open)

- Ngày: 16/12/2026
- Trạng thái: Đã chấp nhận.

## Bối cảnh
Bản rate limit đầu tiên đếm trong bộ nhớ. Chạy 2 bản app sau load balancer thì mỗi bản đếm riêng, khách được gấp đôi giới hạn. Chuyển bộ đếm sang Redis thì nảy ra câu hỏi: Redis chết thì làm gì?

## Các lựa chọn
1. **Fail-closed:** Redis chết thì chặn hết (trả 429 hoặc 503). Ưu: không ai vượt giới hạn. Nhược: một sự cố ở Redis thành sập toàn bộ API ngân hàng.
2. **Fail-open:** Redis chết thì cho qua, ghi cảnh báo. Ưu: API vẫn phục vụ. Nhược: trong lúc Redis chết, không có rate limit.
3. **Dự phòng bằng bộ nhớ:** Redis chết thì tạm đếm trong bộ nhớ từng bản. Ưu: vẫn có giới hạn (dù lỏng gấp N). Nhược: thêm code, thêm trạng thái phải test.

## Quyết định
Chọn cách 2 cho rate limit theo IP/user. Rate limit là lớp bảo vệ chống lạm dụng, không phải nơi giữ đúng sai về tiền. Những thứ giữ đúng sai về tiền (số dư, idempotency) luôn có chốt ở MySQL.

Kèm theo:
- Timeout gọi Redis là 200 ms (mặc định của Lettuce là 60 giây). Nếu để mặc định, Redis chết sẽ làm mọi request treo theo.
- Load balancer và K8s kiểm `/actuator/health/readiness`, không kiểm `/actuator/health`. Đã đo ngày 16/12/2026: Redis chết thì `/actuator/health` trả 503, còn readiness vẫn 200.

## Hệ quả
- Có test chứng minh: `RedisRateLimiterTest.redisDownMeansAllowAndDoNotHang`.
- Phải có cảnh báo (log, sau này là metric) khi rơi vào trường hợp cho qua, để đội vận hành biết.
- Riêng giới hạn sai OTP hoặc sai mật khẩu (F6, F7) là chống dò, nên **fail-closed**: Redis chết thì không cho thử tiếp. Quyết định riêng cho từng loại giới hạn, không áp chung.
