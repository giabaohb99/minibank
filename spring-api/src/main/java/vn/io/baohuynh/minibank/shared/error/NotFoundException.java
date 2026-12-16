package vn.io.baohuynh.minibank.shared.error;

/**
 * Gốc chung cho mọi lỗi "không tìm thấy" của mọi module (tài khoản, khách hàng, giao dịch...).
 * GlobalExceptionHandler chỉ cần bắt class này là ra 404, không phải biết từng module:
 * thêm module mới không phải sửa phần dùng chung.
 */
public abstract class NotFoundException extends RuntimeException {

    protected NotFoundException(String message) {
        super(message);
    }
}
