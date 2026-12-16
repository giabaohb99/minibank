package vn.io.baohuynh.minibank.shared.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Chặn client gọi quá nhanh, TRƯỚC khi request vào tới controller (không tốn công parse JSON,
 * không chạm database).
 *
 * Nhận diện client theo IP. Chưa dùng header kiểu X-Api-Key: khi chưa có đăng nhập, client đổi
 * khóa bừa là được thùng mới, chặn như không. Có Spring Security rồi thì đổi sang theo user đã xác thực.
 * Chạy sau proxy (nginx, Cloudflare) thì IP thật nằm trong X-Forwarded-For: bật
 * server.forward-headers-strategy=native và CHỈ tin header đó khi request đi qua proxy của mình.
 *
 * Filter chạy ngoài Spring MVC nên @RestControllerAdvice không bắt được exception ném ở đây.
 * Vì vậy chuyển exception cho HandlerExceptionResolver: lỗi 429 vẫn ra cùng định dạng JSON
 * với mọi lỗi khác, chỉ viết ở một chỗ (GlobalExceptionHandler).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)          // sau RequestIdFilter, để request bị chặn vẫn có mã
public class RateLimitFilter extends OncePerRequestFilter {

    public static final String LIMIT_HEADER = "RateLimit-Limit";
    public static final String REMAINING_HEADER = "RateLimit-Remaining";

    private final RateLimitProperties properties;
    private final RateLimiter limiter;
    private final HandlerExceptionResolver resolver;

    public RateLimitFilter(RateLimitProperties properties, RateLimiter limiter,
                           @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.properties = properties;
        this.limiter = limiter;
        this.resolver = resolver;
    }

    /** Chỉ giới hạn API nghiệp vụ. Health check, Swagger không tính. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !properties.enabled() || !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean read = HttpMethod.GET.matches(request.getMethod()) || HttpMethod.HEAD.matches(request.getMethod());
        RateLimitProperties.Policy policy = read ? properties.read() : properties.write();
        String key = (read ? "read:" : "write:") + request.getRemoteAddr();

        TokenBucket.Decision decision = limiter.tryConsume(key, policy);
        response.setHeader(LIMIT_HEADER, String.valueOf(policy.capacity()));
        response.setHeader(REMAINING_HEADER, String.valueOf(decision.remaining()));
        if (!decision.allowed()) {
            resolver.resolveException(request, response, null,
                    new RateLimitExceededException(decision.retryAfterSeconds()));
            return;                                // KHÔNG gọi chain.doFilter: request dừng ở đây
        }
        chain.doFilter(request, response);
    }
}
