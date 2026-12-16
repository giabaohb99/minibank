package vn.io.baohuynh.minibank.shared.error;

/**
 * Gốc cho lỗi vi phạm luật nghiệp vụ: dữ liệu đúng định dạng nhưng không được phép
 * (số dư không đủ, vượt hạn mức, quá số tài khoản cho phép). GlobalExceptionHandler map thành 422.
 */
public abstract class BusinessRuleException extends RuntimeException {

    protected BusinessRuleException(String message) {
        super(message);
    }
}
