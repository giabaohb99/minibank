package vn.io.baohuynh.minibank.customer.domain;

import vn.io.baohuynh.minibank.shared.error.NotFoundException;

public class CustomerNotFoundException extends NotFoundException {

    public CustomerNotFoundException(String cifNo) {
        super("Không tìm thấy khách hàng " + cifNo);
    }

    /** Tìm theo CCCD mà không có: thông báo không nhắc lại số CCCD. */
    public static CustomerNotFoundException byNationalId() {
        return new CustomerNotFoundException();
    }

    private CustomerNotFoundException() {
        super("Không tìm thấy khách hàng có CCCD này");
    }
}
