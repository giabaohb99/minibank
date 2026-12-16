package vn.io.baohuynh.minibank.shared.ratelimit;

import java.util.function.LongSupplier;

/**
 * Thuật toán token bucket (thùng thẻ).
 *
 * Mỗi client có một thùng chứa tối đa {@code capacity} thẻ. Mỗi request lấy 1 thẻ;
 * hết thẻ thì bị từ chối (HTTP 429). Thẻ được đổ thêm đều đặn {@code refillPerSecond} thẻ mỗi giây.
 * Nhờ vậy client được phép "dồn" một đợt ngắn (tới capacity request), nhưng về lâu dài
 * không vượt quá tốc độ đổ thẻ.
 *
 * Không chạy luồng nền để đổ thẻ: mỗi lần có request mới tính bù số thẻ từ lần trước tới giờ.
 * synchronized vì nhiều request của cùng client có thể tới cùng lúc trên nhiều luồng.
 */
public final class TokenBucket {

    private static final double NANOS_PER_SECOND = 1_000_000_000d;

    private final int capacity;
    private final double refillPerNano;
    private final LongSupplier clock;     // System::nanoTime khi chạy thật, đồng hồ giả khi test

    private double tokens;
    private long lastRefill;
    private volatile long lastUsed;

    public TokenBucket(int capacity, double refillPerSecond, LongSupplier clock) {
        if (capacity < 1 || refillPerSecond <= 0) {
            throw new IllegalArgumentException("capacity >= 1 và refillPerSecond > 0");
        }
        this.capacity = capacity;
        this.refillPerNano = refillPerSecond / NANOS_PER_SECOND;
        this.clock = clock;
        this.tokens = capacity;
        this.lastRefill = clock.getAsLong();
        this.lastUsed = lastRefill;
    }

    /** Lấy một thẻ. Kết quả cho biết được đi tiếp không, còn mấy thẻ, và nếu bị chặn thì chờ bao lâu. */
    public synchronized Decision tryConsume() {
        long now = clock.getAsLong();
        tokens = Math.min(capacity, tokens + (now - lastRefill) * refillPerNano);
        lastRefill = now;
        lastUsed = now;
        if (tokens >= 1) {
            tokens -= 1;
            return new Decision(true, (int) Math.floor(tokens), 0);
        }
        double nanosUntilOne = (1 - tokens) / refillPerNano;
        long retryAfterSeconds = (long) Math.ceil(nanosUntilOne / NANOS_PER_SECOND);
        return new Decision(false, 0, Math.max(1, retryAfterSeconds));
    }

    public int capacity() {
        return capacity;
    }

    long lastUsed() {
        return lastUsed;
    }

    public record Decision(boolean allowed, int remaining, long retryAfterSeconds) {
    }
}
