package vn.io.baohuynh.minibank.account.api.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/** JSON nạp tiền: {"amount": 500000} */
public record DepositRequest(
        @NotNull(message = "Thiếu số tiền")
        @Positive(message = "Số tiền nạp phải lớn hơn 0")
        @Digits(integer = 17, fraction = 2, message = "Số tiền tối đa 2 chữ số thập phân")
        BigDecimal amount) {
}
