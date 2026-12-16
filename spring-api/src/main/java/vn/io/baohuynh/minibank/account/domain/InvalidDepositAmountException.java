package vn.io.baohuynh.minibank.account.domain;

import vn.io.baohuynh.minibank.shared.error.BusinessRuleException;

final class InvalidDepositAmountException extends BusinessRuleException {
    InvalidDepositAmountException() {
        super("Số tiền nạp phải lớn hơn 0");
    }
}
