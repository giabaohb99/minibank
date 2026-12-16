package vn.io.baohuynh.minibank.shared.ratelimit;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

/**
 * Bản dùng Redis: mọi bản app hỏi chung một bộ đếm, nên chạy 3 bản sau load balancer vẫn đúng giới hạn.
 *
 * Toàn bộ thuật toán nằm trong ratelimit/token_bucket.lua và chạy nguyên tử trong Redis
 * (một lần gọi mạng, không cần khóa). Nếu làm bằng GET rồi SET từ Java thì 2 request cùng lúc
 * có thể cùng đọc "còn 1 lượt" và cùng được qua.
 *
 * Redis chết thì CHO QUA (fail-open) và ghi cảnh báo, xem ADR-0006: rate limit là lớp bảo vệ,
 * không phải nơi giữ đúng sai về tiền. Chặn hết mọi request chỉ vì Redis chết thì
 * một sự cố nhỏ thành sập toàn bộ ngân hàng.
 */
public class RedisRateLimiter implements RateLimiter {

    static final String KEY_PREFIX = "rl:";
    private static final Logger log = LoggerFactory.getLogger(RedisRateLimiter.class);

    @SuppressWarnings("rawtypes")
    private static final RedisScript<List> SCRIPT =
            RedisScript.of(new ClassPathResource("ratelimit/token_bucket.lua"), List.class);

    private final StringRedisTemplate redis;

    public RedisRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public RateLimitDecision tryConsume(String key, RateLimitProperties.Policy policy) {
        try {
            List<?> result = redis.execute(SCRIPT, List.of(KEY_PREFIX + key),
                    String.valueOf(policy.capacity()), String.valueOf(policy.refillPerSecond()));
            return new RateLimitDecision(
                    ((Number) result.get(0)).intValue() == 1,
                    ((Number) result.get(1)).intValue(),
                    ((Number) result.get(2)).longValue());
        } catch (DataAccessException e) {
            log.warn("Không gọi được Redis, rate limit tạm cho qua: {}", e.getMessage());
            return RateLimitDecision.allowWithoutCounting(policy.capacity());
        }
    }
}
