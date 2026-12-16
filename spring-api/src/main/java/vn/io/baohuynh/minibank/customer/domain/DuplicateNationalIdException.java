package vn.io.baohuynh.minibank.customer.domain;

import vn.io.baohuynh.minibank.shared.error.ConflictException;
import vn.io.baohuynh.minibank.shared.privacy.Masking;

/**
 * CCCD đã có hồ sơ. Thông báo chỉ chứa CCCD đã che.
 *
 * Cố ý KHÔNG gắn exception gốc (DataIntegrityViolationException) làm cause: message của nó chứa
 * CCCD đầy đủ ("Duplicate entry '079...'"). Chỗ nào in stack trace là lộ (T13).
 * Thường thì phải giữ cause để dễ debug; ở đây quyền riêng tư được ưu tiên hơn.
 */
public class DuplicateNationalIdException extends ConflictException {

    public DuplicateNationalIdException(String nationalId) {
        super("CCCD " + Masking.nationalId(nationalId) + " đã có hồ sơ khách hàng");
    }
}
