package vn.io.baohuynh.minibank.shared.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

/** Test thuật toán bằng đồng hồ giả: tua thời gian bằng tay, không phải Thread.sleep. */
class TokenBucketTest {

    private static final long SECOND = 1_000_000_000L;

    private final AtomicLong now = new AtomicLong();

    @Test
    void allowsBurstUpToCapacityThenBlocks() {
        TokenBucket bucket = new TokenBucket(3, 1, now::get);

        assertThat(bucket.tryConsume().remaining()).isEqualTo(2);
        assertThat(bucket.tryConsume().remaining()).isEqualTo(1);
        assertThat(bucket.tryConsume().allowed()).isTrue();

        RateLimitDecision blocked = bucket.tryConsume();
        assertThat(blocked.allowed()).isFalse();
        assertThat(blocked.retryAfterSeconds()).isEqualTo(1);
    }

    @Test
    void refillsOverTimeButNeverAboveCapacity() {
        TokenBucket bucket = new TokenBucket(2, 1, now::get);
        bucket.tryConsume();
        bucket.tryConsume();
        assertThat(bucket.tryConsume().allowed()).isFalse();

        now.addAndGet(SECOND);                         // 1 giây: đổ thêm 1 thẻ
        assertThat(bucket.tryConsume().allowed()).isTrue();
        assertThat(bucket.tryConsume().allowed()).isFalse();

        now.addAndGet(100 * SECOND);                   // rất lâu: thùng đầy, nhưng chỉ tới capacity
        assertThat(bucket.tryConsume().remaining()).isEqualTo(1);
    }

    @Test
    void retryAfterReflectsSlowRefill() {
        TokenBucket bucket = new TokenBucket(1, 0.2, now::get);   // 1 thẻ mỗi 5 giây
        bucket.tryConsume();

        assertThat(bucket.tryConsume().retryAfterSeconds()).isEqualTo(5);
    }

    @Test
    void limiterKeepsSeparateBucketsAndEvictsIdleOnes() {
        InMemoryRateLimiter limiter = new InMemoryRateLimiter(now::get);
        RateLimitProperties.Policy policy = new RateLimitProperties.Policy(1, 1);

        assertThat(limiter.tryConsume("read:1.1.1.1", policy).allowed()).isTrue();
        assertThat(limiter.tryConsume("read:1.1.1.1", policy).allowed()).isFalse();
        assertThat(limiter.tryConsume("read:2.2.2.2", policy).allowed()).isTrue();   // IP khác, thùng khác
        assertThat(limiter.size()).isEqualTo(2);

        now.addAndGet(11 * 60 * SECOND);
        limiter.evictIdle();
        assertThat(limiter.size()).isZero();
    }
}
