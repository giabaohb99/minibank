package vn.io.baohuynh.minibank.account.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import vn.io.baohuynh.minibank.account.domain.Account;
import vn.io.baohuynh.minibank.shared.web.ApiTime;

/**
 * DTO trả về cho client. Không trả thẳng entity vì:
 * đổi entity (thêm cột nội bộ) sẽ vô tình đổi API, và dễ lộ dữ liệu không nên lộ (ví dụ id nội bộ).
 */
public record AccountResponse(String number, String ownerName, BigDecimal balance,
                              @JsonProperty(ApiTime.CREATED_AT) String createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getNumber(), account.getOwnerName(), account.getBalance(),
                ApiTime.format(account.getCreatedAt()));
    }
}
