package vn.io.baohuynh.minibank.shared.error;

/**
 * Gốc cho lỗi "xung đột với trạng thái hiện có": trùng dữ liệu duy nhất (CCCD đã có hồ sơ),
 * hoặc thao tác không hợp với trạng thái (khóa một hồ sơ đang bị khóa). GlobalExceptionHandler map thành 409.
 */
public abstract class ConflictException extends RuntimeException {

    protected ConflictException(String message) {
        super(message);
    }
}
