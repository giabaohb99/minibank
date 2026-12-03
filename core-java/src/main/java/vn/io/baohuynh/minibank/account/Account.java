package vn.io.baohuynh.minibank.account;

import java.math.BigDecimal;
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

    private final String accountNumber;
    private final Customer owner;
    private BigDecimal balance = BigDecimal.ZERO;

    public Account(String accountNumber, Customer owner) {
        // accountNumber = "";
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Số tài khoản không được để trống");
        }
        // System.out.println("khách hàng " + owner);
        // System.out.println("khách hàng " + owner.getFullName());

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
