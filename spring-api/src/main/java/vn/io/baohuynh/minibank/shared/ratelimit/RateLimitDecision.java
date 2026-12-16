package vn.io.baohuynh.minibank.shared.ratelimit;

/**
 * Kết quả một lần xin lượt: được đi tiếp không, còn mấy lượt, bị chặn thì chờ mấy giây.
 * Cả hai bản cài đặt (bộ nhớ, Redis) đều trả về kiểu này, nên filter không cần biết bản nào đang chạy.
 */
public record RateLimitDecision(boolean allowed, int remaining, long retryAfterSeconds) {

    /** Dùng khi không hỏi được bộ đếm (Redis chết) mà vẫn cho qua. */
    static RateLimitDecision allowWithoutCounting(int capacity) {
        return new RateLimitDecision(true, capacity, 0);
    }
}
