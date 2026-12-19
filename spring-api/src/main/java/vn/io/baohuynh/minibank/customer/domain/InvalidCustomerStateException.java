package vn.io.baohuynh.minibank.customer.domain;

import vn.io.baohuynh.minibank.shared.error.ConflictException;

public class InvalidCustomerStateException extends ConflictException {

    public InvalidCustomerStateException(String cifNo, CustomerStatus status, String action) {
        super("Khách hàng %s đang ở trạng thái %s, không thể %s".formatted(cifNo, status, action));
    }
}
