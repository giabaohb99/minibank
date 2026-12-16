package vn.io.baohuynh.minibank.account.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import vn.io.baohuynh.minibank.shared.time.EpochMicrosConverter;

/**
 * Entity: một dòng trong bảng accounts. Hibernate đọc các annotation để biết
 * class này ứng với bảng nào, field nào ứng với cột nào.
 *
 * Luật nghiệp vụ (nạp tiền, kiểm tra số tiền) đặt ngay trong entity,
 * service chỉ điều phối: tìm tài khoản, gọi hàm của entity, lưu lại.
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Số tài khoản 9 chữ số. Sinh từ id sau lần lưu đầu, nên lúc mới tạo còn rỗng. */
    @Column(unique = true, length = 9)
    private String number;

    @Column(nullable = false, length = 100)
    private String ownerName;

    /** Tiền: BigDecimal, 2 chữ số thập phân. Không bao giờ dùng double (Bài 1). */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Convert(converter = EpochMicrosConverter.class)
    @Column(name = "created_at_epoch_us", nullable = false, updatable = false)
    private Instant createdAt;

    /** JPA bắt buộc có constructor không tham số. Để protected cho code khác khỏi gọi nhầm. */
    protected Account() {
    }

    public Account(String ownerName, Instant now) {
        this.ownerName = ownerName;
        this.balance = BigDecimal.ZERO.setScale(2);
        this.createdAt = java.util.Objects.requireNonNull(now, "now");
    }

    /** Gọi một lần, ngay sau khi database cấp id. Ví dụ id 1 thành 100000001. */
    public void assignNumber() {
        if (number != null) {
            throw new IllegalStateException("Tài khoản đã có số: " + number);
        }
        this.number = String.valueOf(100_000_000L + id);
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidDepositAmountException();
        }
        this.balance = this.balance.add(amount);
    }

    public Long getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
