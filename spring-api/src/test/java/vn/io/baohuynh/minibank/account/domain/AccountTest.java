package vn.io.baohuynh.minibank.account.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Test luật nghiệp vụ thuần Java: không dựng Spring, không database, chạy trong vài mili giây. */
class AccountTest {

    @Test
    void newAccountStartsAtZero() {
        assertThat(new Account("An").getBalance()).isEqualByComparingTo("0");
    }

    @Test
    void depositAddsExactly() {
        Account account = new Account("An");
        account.deposit(new BigDecimal("0.10"));
        account.deposit(new BigDecimal("0.20"));

        assertThat(account.getBalance()).isEqualByComparingTo("0.30");      // double sẽ ra 0.30000000000000004
    }

    @Test
    void nonPositiveDepositIsRejected() {
        Account account = new Account("An");

        assertThatThrownBy(() -> account.deposit(BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> account.deposit(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
