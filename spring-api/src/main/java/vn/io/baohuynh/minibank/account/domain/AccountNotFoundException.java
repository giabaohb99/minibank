package vn.io.baohuynh.minibank.account.domain;

import vn.io.baohuynh.minibank.shared.error.NotFoundException;

public class AccountNotFoundException extends NotFoundException {

    public AccountNotFoundException(String number) {
        super("Không tìm thấy tài khoản " + number);
    }
}
