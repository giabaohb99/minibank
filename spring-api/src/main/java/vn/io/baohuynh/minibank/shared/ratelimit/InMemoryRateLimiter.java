package vn.io.baohuynh.minibank.shared.ratelimit;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

/**
 * Bản lưu trong bộ nhớ: mỗi (mức, client) một TokenBucket.
 *
 * Chỉ đúng khi chạy MỘT bản ứng dụng. Chạy 3 bản sau load balancer thì mỗi bản đếm riêng,
 * client được gấp 3. Khi đó dùng {@link RedisRateLimiter} (minibank.rate-limit.store=redis).
 * Giữ lại bản này để chạy không cần Redis và để so sánh hai cách cài đặt cùng một interface.
 */
public class InMemoryRateLimiter implements RateLimiter {

    private static final long IDLE_NANOS = 10L * 60 * 1_000_000_000L;      // 10 phút không gọi thì bỏ thùng
    private static final int CLEANUP_EVERY = 1_000;

    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();
    private final AtomicLong calls = new AtomicLong();
    private final LongSupplier clock;

    public InMemoryRateLimiter(LongSupplier clock) {
        this.clock = clock;
    }

    @Override
    public RateLimitDecision tryConsume(String key, RateLimitProperties.Policy policy) {
        if (calls.incrementAndGet() % CLEANUP_EVERY == 0) {
            evictIdle();
        }
        TokenBucket bucket = buckets.computeIfAbsent(key,
                k -> new TokenBucket(policy.capacity(), policy.refillPerSecond(), clock));
        return bucket.tryConsume();
    }

    /** Không dọn thì mỗi IP từng ghé để lại một thùng mãi mãi: bị dò bằng nhiều IP là đầy bộ nhớ. */
    void evictIdle() {
        long now = clock.getAsLong();
        buckets.values().removeIf(b -> now - b.lastUsed() > IDLE_NANOS);
    }

    int size() {
        return buckets.size();
    }
}
