package vn.io.baohuynh.minibank.shared.ratelimit;

/** Client gọi quá nhanh. GlobalExceptionHandler đổi thành HTTP 429 kèm header Retry-After. */
public class RateLimitExceededException extends RuntimeException {

    private final long retryAfterSeconds;

    public RateLimitExceededException(long retryAfterSeconds) {
        super("Gọi quá nhiều, thử lại sau " + retryAfterSeconds + " giây");
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long retryAfterSeconds() {
        return retryAfterSeconds;
    }
}
