package vn.io.baohuynh.minibank.account.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import vn.io.baohuynh.minibank.account.domain.Account;

/**
 * DTO trả về cho client. Không trả thẳng entity vì:
 * đổi entity (thêm cột nội bộ) sẽ vô tình đổi API, và dễ lộ dữ liệu không nên lộ (ví dụ id nội bộ).
 */
public record AccountResponse(String number, String ownerName, BigDecimal balance, Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getNumber(), account.getOwnerName(), account.getBalance(),
                account.getCreatedAt());
    }
}
