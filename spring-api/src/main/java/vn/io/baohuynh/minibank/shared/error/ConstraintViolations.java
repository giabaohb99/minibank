package vn.io.baohuynh.minibank.shared.error;

import org.springframework.dao.DataIntegrityViolationException;

/**
 * Đọc xem lỗi ghi database là do vi phạm ràng buộc NÀO, dựa vào tên ràng buộc đặt trong migration
 * (quy ước 02: uk_..., fk_..., ck_...). Nhờ đặt tên tường minh mà code đổi được lỗi kỹ thuật
 * thành lỗi nghiệp vụ dễ hiểu, ví dụ uk_customers_national_id thành "CCCD đã có hồ sơ".
 */
public final class ConstraintViolations {

    private ConstraintViolations() {
    }

    /** true nếu lỗi do vi phạm đúng ràng buộc có tên {@code constraintName}. */
    public static boolean violates(DataIntegrityViolationException e, String constraintName) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof org.hibernate.exception.ConstraintViolationException hibernate
                    && matches(hibernate.getConstraintName(), constraintName)) {
                return true;
            }
            // MySQL 8 báo: Duplicate entry '...' for key 'customers.uk_customers_national_id'
            String message = t.getMessage();
            if (message != null && (message.contains("'" + constraintName + "'")
                    || message.contains("." + constraintName + "'"))) {
                return true;
            }
        }
        return false;
    }

    private static boolean matches(String actual, String expected) {
        return actual != null && (actual.equalsIgnoreCase(expected) || actual.toLowerCase().endsWith("." + expected));
    }
}
