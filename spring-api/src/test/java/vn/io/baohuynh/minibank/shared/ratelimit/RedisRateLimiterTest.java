package vn.io.baohuynh.minibank.shared.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import vn.io.baohuynh.minibank.support.IntegrationTest;

/** Kiểm bản Redis bằng Redis thật: dùng chung bộ đếm giữa nhiều "bản app", đúng khi gọi song song, Redis chết thì cho qua. */
class RedisRateLimiterTest extends IntegrationTest {

    private static final RateLimitProperties.Policy FIVE_PER_HOUR = new RateLimitProperties.Policy(5, 5.0 / 3600);

    @Test
    void twoAppInstancesShareOneBucket() {
        // Hai đối tượng khác nhau, giống 2 bản app chạy sau load balancer, cùng trỏ vào một Redis.
        RateLimiter appA = new RedisRateLimiter(redis);
        RateLimiter appB = new RedisRateLimiter(redis);

        int allowed = 0;
        for (int i = 0; i < 6; i++) {
            RateLimiter app = (i % 2 == 0) ? appA : appB;
            if (app.tryConsume("write:198.51.100.1", FIVE_PER_HOUR).allowed()) {
                allowed++;
            }
        }
        assertThat(allowed).isEqualTo(5);          // bộ nhớ riêng từng bản thì sẽ là 6 (mỗi bản 3)
    }

    @Test
    void concurrentRequestsNeverExceedCapacity() throws Exception {
        RateLimiter limiter = new RedisRateLimiter(redis);
        AtomicInteger allowed = new AtomicInteger();
        try (ExecutorService pool = Executors.newFixedThreadPool(16)) {
            for (int i = 0; i < 100; i++) {
                pool.submit(() -> {
                    if (limiter.tryConsume("write:198.51.100.2", FIVE_PER_HOUR).allowed()) {
                        allowed.incrementAndGet();
                    }
                });
            }
        }
        // Script Lua chạy nguyên tử nên 100 luồng tranh nhau cũng chỉ đúng 5 lượt qua.
        assertThat(allowed).hasValue(5);
    }

    @Test
    void blockedRequestGetsRetryAfter() {
        RateLimiter limiter = new RedisRateLimiter(redis);
        for (int i = 0; i < 5; i++) {
            limiter.tryConsume("write:198.51.100.3", FIVE_PER_HOUR);
        }
        RateLimitDecision blocked = limiter.tryConsume("write:198.51.100.3", FIVE_PER_HOUR);
        assertThat(blocked.allowed()).isFalse();
        assertThat(blocked.remaining()).isZero();
        assertThat(blocked.retryAfterSeconds()).isBetween(700L, 721L);   // 1 lượt mỗi 720 giây
    }

    @Test
    void redisDownMeansAllowAndDoNotHang() {
        // Trỏ vào một cổng không có Redis nào.
        LettuceConnectionFactory deadFactory = new LettuceConnectionFactory(
                new RedisStandaloneConfiguration("localhost", 1),
                LettuceClientConfiguration.builder().commandTimeout(Duration.ofMillis(200)).build());
        deadFactory.afterPropertiesSet();
        try {
            RateLimiter limiter = new RedisRateLimiter(new StringRedisTemplate(deadFactory));
            long start = System.nanoTime();
            RateLimitDecision decision = limiter.tryConsume("write:198.51.100.4", FIVE_PER_HOUR);
            long tookMs = (System.nanoTime() - start) / 1_000_000;

            assertThat(decision.allowed()).isTrue();      // fail-open, xem ADR-0006
            assertThat(tookMs).isLessThan(3_000);         // không treo request
        } finally {
            deadFactory.destroy();
        }
    }
}
