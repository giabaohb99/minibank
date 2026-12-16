package vn.io.baohuynh.minibank.shared.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cấu hình rate limit, đọc từ application.yml (khóa minibank.rate-limit.*).
 * Đổi số không cần sửa code; môi trường khác nhau (dev, prod) đặt số khác nhau.
 *
 * Hai mức: đọc (GET) rộng tay, ghi (POST/PUT/PATCH/DELETE) chặt hơn,
 * vì lệnh ghi tốn tài nguyên và nguy hiểm hơn khi bị spam (ví dụ dò mã, tạo giao dịch hàng loạt).
 */
@ConfigurationProperties(prefix = "minibank.rate-limit")
public record RateLimitProperties(boolean enabled, Store store, Policy read, Policy write) {

    /** Bộ đếm nằm ở đâu. Xem {@link RateLimiter}. */
    public enum Store { MEMORY, REDIS }

    public record Policy(int capacity, double refillPerSecond) {
    }
}
