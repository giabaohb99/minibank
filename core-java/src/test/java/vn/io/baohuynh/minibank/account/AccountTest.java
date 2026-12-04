package vn.io.baohuynh.minibank.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.io.baohuynh.minibank.customer.Customer;
import java.time.LocalDate;

class AccountTest {

    private Account account;
    private static final LocalDate DAY = LocalDate.of(2026, 12, 3);

    // Chạy trước MỖI test, nên test nào cũng bắt đầu từ một tài khoản mới có
    // 1.000.000 đ.
    @BeforeEach
    void setUp() {
        account = new Account("100000001", new Customer("Nguyễn Văn An"));
        account.deposit(new BigDecimal("1000000"));
    }

    @Test
    void depositPositiveAmountIncreasesBalance() {
        account.deposit(new BigDecimal("500000"));

        assertEquals(new BigDecimal("1500000"), account.getBalance());
    }

    // Lỗi 1 trong code cũ: nạp số âm bị trừ tiền mà không báo lỗi.
    @Test
    void depositNegativeAmountIsRejectedAndBalanceUnchanged() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("-500000")));

        assertEquals(new BigDecimal("1000000"), account.getBalance());
    }

    @Test
    void depositZeroIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(BigDecimal.ZERO));
    }

    // Lỗi 3 trong code cũ: nhận 100.555 đ, rồi làm tròn tự sinh ra tiền.
    @Test
    void depositFractionOfDongIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("100.555")));

        assertEquals(new BigDecimal("1000000"), account.getBalance());
    }

    @Test
    void withdrawDecreasesBalance() {
        account.withdraw(new BigDecimal("300000"), DAY);

        assertEquals(new BigDecimal("700000"), account.getBalance());
    }

    @Test
    void withdrawWholeBalanceLeavesZero() {
        account.withdraw(new BigDecimal("1000000"), DAY);

        assertEquals(0, account.getBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void withdrawMoreThanBalanceIsRejectedAndBalanceUnchanged() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> account.withdraw(new BigDecimal("1000001"), DAY));

        assertEquals("Số dư không đủ: số dư 1.000.000 đ, muốn rút 1.000.001 đ", error.getMessage());
        assertEquals(new BigDecimal("1000000"), account.getBalance());
    }

    @Test
    void withdrawNegativeAmountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("-1"), DAY));
    }
}
