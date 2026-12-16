package vn.io.baohuynh.minibank.shared.ratelimit;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/** Chọn bản cài đặt RateLimiter theo minibank.rate-limit.store (mặc định redis). */
@Configuration
@EnableConfigurationProperties(RateLimitProperties.class)
public class RateLimitConfig {

    @Bean
    @ConditionalOnProperty(name = "minibank.rate-limit.store", havingValue = "redis", matchIfMissing = true)
    RateLimiter redisRateLimiter(StringRedisTemplate redis) {
        return new RedisRateLimiter(redis);
    }

    @Bean
    @ConditionalOnProperty(name = "minibank.rate-limit.store", havingValue = "memory")
    RateLimiter inMemoryRateLimiter() {
        return new InMemoryRateLimiter(System::nanoTime);
    }
}
