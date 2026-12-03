package vn.io.baohuynh.minibank.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.io.baohuynh.minibank.customer.Customer;

/**
 * Bài 2, nhiệm vụ 1: khóa tài khoản.
 * Quy tắc: tài khoản bị khóa thì không nạp, không rút được. Mở khóa thì dùng lại bình thường.
 */
class AccountLockTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 3);

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("100000001", new Customer("Nguyễn Văn An"));
        account.deposit(new BigDecimal("1000000"));
    }

    @Test
    void newAccountIsNotLocked() {
        assertFalse(account.isLocked());
    }

    @Test
    void lockMakesAccountLocked() {
        account.lock();

        assertTrue(account.isLocked());
    }

    @Test
    void lockingTwiceKeepsAccountLocked() {
        account.lock();
        account.lock();

        assertTrue(account.isLocked());
    }

    @Test
    void depositIntoLockedAccountIsRejectedAndBalanceUnchanged() {
        account.lock();

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> account.deposit(new BigDecimal("500000")));

        assertEquals("Tài khoản 100000001 đang bị khóa", error.getMessage());
        assertEquals(new BigDecimal("1000000"), account.getBalance());
    }

    @Test
    void withdrawFromLockedAccountIsRejectedAndBalanceUnchanged() {
        account.lock();

        assertThrows(IllegalStateException.class, () -> account.withdraw(new BigDecimal("100000"), DAY));

        assertEquals(new BigDecimal("1000000"), account.getBalance());
    }

    // Thứ tự kiểm tra: khóa trước, số tiền sau.
    // Tài khoản đã khóa thì báo "đang bị khóa", dù số tiền có sai.
    @Test
    void lockIsCheckedBeforeAmount() {
        account.lock();

        assertThrows(IllegalStateException.class, () -> account.deposit(new BigDecimal("-1")));
    }

    @Test
    void unlockMakesAccountUsableAgain() {
        account.lock();
        account.unlock();

        account.deposit(new BigDecimal("500000"));

        assertFalse(account.isLocked());
        assertEquals(new BigDecimal("1500000"), account.getBalance());
    }
}
