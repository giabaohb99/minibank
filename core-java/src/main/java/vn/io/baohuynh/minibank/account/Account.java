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
    private boolean locked;
    private LocalDate lastWithdrawDate;
    private BigDecimal withdrawnOnLastDate = BigDecimal.ZERO;

    public Account(String accountNumber, Customer owner) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Số tài khoản không được để trống");
        }
        this.accountNumber = accountNumber;
        this.owner = Objects.requireNonNull(owner, "Tài khoản phải có chủ");
    }

    public void deposit(BigDecimal amount) {
        requireNotLocked();
        BigDecimal validAmount = Money.requirePositiveVnd(amount);
        balance = balance.add(validAmount);
    }

    public void lock() {
        locked = true;
    }

    public void unlock() {
        locked = false;
    }

    public boolean isLocked() {
        return locked;
    }

    // hạn mức rút trong ngày
    public void withdraw(BigDecimal amount, LocalDate date) {
        // kiểm tra khóa
        requireNotLocked();

        BigDecimal validAmount = Money.requirePositiveVnd(amount);
        Objects.requireNonNull(date, "Chưa có ngày giao dịch");
        if (validAmount.compareTo(balance) > 0) {
            throw new IllegalArgumentException("Số dư không đủ: số dư " + Money.format(balance)
                    + ", muốn rút " + Money.format(validAmount));

        }

        // kiểm tra hạn mức rút trong ngày, nếu rút cùng thì cộng dồn
        BigDecimal withdrawnToday = date.equals(lastWithdrawDate) ? withdrawnOnLastDate : BigDecimal.ZERO;
        BigDecimal totalAfterWithdraw = withdrawnToday.add(validAmount);

        if (totalAfterWithdraw.compareTo(DAILY_WITHDRAW_LIMIT) > 0) {
            throw new IllegalStateException("Vượt hạn mức rút trong ngày: đã rút " + Money.format(withdrawnToday)
                    + ", muốn rút " + Money.format(validAmount)
                    + ", hạn mức " + Money.format(DAILY_WITHDRAW_LIMIT));
        }

        // cập nhật lại lastWithdrawDate, withdrawnOnLastDate, balance
        lastWithdrawDate = date;
        withdrawnOnLastDate = totalAfterWithdraw;
        balance = balance.subtract(validAmount);

    }

    // Kiểm tra tài khoản có bị khóa không. Nếu có thì ném exception.
    private void requireNotLocked() {
        if (locked) {
            throw new IllegalStateException("Tài khoản " + accountNumber + " đang bị khóa");
        }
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
