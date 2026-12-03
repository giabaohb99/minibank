package vn.io.baohuynh.minibank.account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import vn.io.baohuynh.minibank.customer.Customer;
import vn.io.baohuynh.minibank.money.Money;

/**
 * Tài khoản thanh toán. Giữ số dư và tự bảo vệ quy tắc của nó:
 * - chỉ nạp, rút số tiền lớn hơn 0 và không có phần lẻ;
 * - không rút quá số dư.
 * Class này không đọc bàn phím, không in ra màn hình. Sai quy tắc thì ném
 * exception để bên gọi biết.
 */
public class Account {

    /** Hạn mức tổng số tiền được rút trong một ngày. */
    public static final BigDecimal DAILY_WITHDRAW_LIMIT = new BigDecimal("20000000");

    private final String accountNumber;
    private final Customer owner;
    private BigDecimal balance = BigDecimal.ZERO;

    public Account(String accountNumber, Customer owner) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Số tài khoản không được để trống");
        }
        this.accountNumber = accountNumber;
        this.owner = Objects.requireNonNull(owner, "Tài khoản phải có chủ");
    }

    public void deposit(BigDecimal amount) {
        BigDecimal validAmount = Money.requirePositiveVnd(amount);
        balance = balance.add(validAmount);
    }

    public void withdraw(BigDecimal amount) {
        BigDecimal validAmount = Money.requirePositiveVnd(amount);
        if (validAmount.compareTo(balance) > 0) {
            throw new IllegalArgumentException("Số dư không đủ: số dư " + Money.format(balance)
                    + ", muốn rút " + Money.format(validAmount));
        }
        balance = balance.subtract(validAmount);
    }

    // ===== Bài 2: anh tự viết phần thân 4 hàm dưới đây cho các test xanh. =====
    // Đọc yêu cầu ở docs/giao-an/gd1/bai-02-class-object-dong-goi-va-test.md, mục C.4 và C.5.

    public void lock() {
        throw new UnsupportedOperationException("Bài 2: chưa làm");
    }

    public void unlock() {
        throw new UnsupportedOperationException("Bài 2: chưa làm");
    }

    public boolean isLocked() {
        throw new UnsupportedOperationException("Bài 2: chưa làm");
    }

    public void withdraw(BigDecimal amount, LocalDate date) {
        throw new UnsupportedOperationException("Bài 2: chưa làm");
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
