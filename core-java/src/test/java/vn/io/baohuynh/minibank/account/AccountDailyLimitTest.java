package vn.io.baohuynh.minibank.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.io.baohuynh.minibank.customer.Customer;

/**
 * Bài 2, nhiệm vụ 2: hạn mức rút trong ngày.
 * Quy tắc: tổng tiền rút trong cùng một ngày không vượt Account.DAILY_WITHDRAW_LIMIT (20.000.000 đ).
 * Sang ngày khác thì tính lại từ 0. Lần rút bị từ chối thì không tính vào hạn mức.
 */
class AccountDailyLimitTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 12, 3);
    private static final LocalDate DAY_2 = LocalDate.of(2026, 12, 4);

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("100000001", new Customer("Nguyễn Văn An"));
        account.deposit(new BigDecimal("100000000"));
    }

    @Test
    void withdrawingExactlyTheDailyLimitIsAllowed() {
        account.withdraw(new BigDecimal("20000000"), DAY_1);

        assertEquals(new BigDecimal("80000000"), account.getBalance());
    }

    @Test
    void singleWithdrawalOverTheLimitIsRejected() {
        assertThrows(IllegalStateException.class, () -> account.withdraw(new BigDecimal("20000001"), DAY_1));

        assertEquals(new BigDecimal("100000000"), account.getBalance());
    }

    @Test
    void withdrawalsOnTheSameDayAreAddedUp() {
        account.withdraw(new BigDecimal("15000000"), DAY_1);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> account.withdraw(new BigDecimal("6000000"), DAY_1));

        assertEquals("Vượt hạn mức rút trong ngày: đã rút 15.000.000 đ, muốn rút 6.000.000 đ, hạn mức 20.000.000 đ",
                error.getMessage());
        assertEquals(new BigDecimal("85000000"), account.getBalance());
    }

    @Test
    void severalWithdrawalsMayReachTheLimitExactly() {
        account.withdraw(new BigDecimal("15000000"), DAY_1);
        account.withdraw(new BigDecimal("5000000"), DAY_1);

        assertEquals(new BigDecimal("80000000"), account.getBalance());
    }

    @Test
    void aNewDayStartsFromZero() {
        account.withdraw(new BigDecimal("20000000"), DAY_1);
        account.withdraw(new BigDecimal("20000000"), DAY_2);

        assertEquals(new BigDecimal("60000000"), account.getBalance());
    }

    @Test
    void rejectedWithdrawalOverLimitDoesNotCount() {
        assertThrows(IllegalStateException.class, () -> account.withdraw(new BigDecimal("25000000"), DAY_1));

        account.withdraw(new BigDecimal("20000000"), DAY_1);

        assertEquals(new BigDecimal("80000000"), account.getBalance());
    }

    @Test
    void rejectedWithdrawalForLowBalanceDoesNotCount() {
        Account smallAccount = new Account("100000002", new Customer("Trần Thị Bình"));
        smallAccount.deposit(new BigDecimal("10000000"));

        assertThrows(IllegalArgumentException.class,
                () -> smallAccount.withdraw(new BigDecimal("15000000"), DAY_1));

        smallAccount.deposit(new BigDecimal("50000000"));
        smallAccount.withdraw(new BigDecimal("20000000"), DAY_1);

        assertEquals(new BigDecimal("40000000"), smallAccount.getBalance());
    }
}
