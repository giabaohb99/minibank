package vn.io.baohuynh.minibank.shared.ratelimit;

/**
 * Hợp đồng của bộ đếm rate limit. Filter chỉ phụ thuộc vào interface này.
 *
 * Có 2 bản cài đặt, chọn bằng minibank.rate-limit.store:
 * - memory: {@link InMemoryRateLimiter}, nhanh, không cần Redis, chỉ đúng với 1 bản app.
 * - redis:  {@link RedisRateLimiter}, mọi bản app dùng chung một bộ đếm.
 *
 * Đổi bản cài đặt không phải sửa filter: đây là lợi ích thực tế của "lập trình theo interface".
 */
public interface RateLimiter {

    /**
     * Xin một lượt cho client.
     *
     * @param key    định danh client và mức, ví dụ "write:203.0.113.7"
     * @param policy sức chứa và tốc độ hồi lượt của mức đó
     */
    RateLimitDecision tryConsume(String key, RateLimitProperties.Policy policy);
}
