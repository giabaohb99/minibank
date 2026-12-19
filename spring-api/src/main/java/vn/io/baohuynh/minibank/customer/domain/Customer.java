package vn.io.baohuynh.minibank.customer.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.Objects;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.io.baohuynh.minibank.shared.time.EpochMicrosConverter;

/**
 * Hồ sơ khách hàng (CIF: Customer Information File). Một khách có thể có nhiều tài khoản (F2).
 *
 * Không có setter công khai. Muốn đổi gì thì qua hàm nghiệp vụ, mỗi hàm tự kiểm luật của nó.
 * Định dạng (CCCD 12 số, SĐT 10 số) đã kiểm ở DTO bằng @Valid; entity chỉ chặn những thứ
 * không bao giờ được xảy ra dù gọi từ đâu (null, rỗng).
 */
@Entity
@Table(name = "customers")
public class Customer {

    /** Mã CIF = 10.000.000 + id, luôn đủ 8 chữ số. id 1 thành 10000001. */
    private static final long CIF_BASE = 10_000_000L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.CHAR)                 // cột CHAR(8), không phải VARCHAR
    @Column(length = 8, unique = true)
    private String cifNo;

    @Column(nullable = false, length = 100)
    private String fullName;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 12, unique = true, updatable = false)
    private String nationalId;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 10)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CustomerStatus status;

    @Convert(converter = EpochMicrosConverter.class)
    @Column(name = "created_at_epoch_us", nullable = false, updatable = false)
    private Instant createdAt;

    @Convert(converter = EpochMicrosConverter.class)
    @Column(name = "updated_at_epoch_us", nullable = false)
    private Instant updatedAt;

    /** Khóa lạc quan: 2 giao dịch viên cùng sửa một hồ sơ thì người lưu sau bị báo lỗi, không ghi đè mất. */
    @Version
    private long version;

    protected Customer() {
    }

    /**
     * @param now giờ hiện tại, truyền từ service (lấy qua Clock) để test cố định được giờ
     */
    public Customer(String fullName, String nationalId, String phone, Instant now) {
        this.fullName = normalizeName(fullName);
        this.nationalId = requireText(nationalId, "nationalId");
        this.phone = requireText(phone, "phone");
        this.status = CustomerStatus.ACTIVE;
        this.createdAt = Objects.requireNonNull(now, "now");
        this.updatedAt = now;
    }

    /** Gọi một lần, ngay sau khi database cấp id. */
    public void assignCifNo() {
        if (cifNo != null) {
            throw new IllegalStateException("Khách hàng đã có mã CIF: " + cifNo);
        }
        if (id == null) {
            throw new IllegalStateException("Chưa lưu xuống database nên chưa có id");
        }
        this.cifNo = String.valueOf(CIF_BASE + id);
    }

    public void changeStatus(CustomerStatus target, Instant now) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(now, "now");
        if (status == target) {
            String action = switch (target) {
                case ACTIVE -> "mở khóa";
                case LOCKED -> "khóa";
            };
            throw new InvalidCustomerStateException(cifNo, status, action);
        }
        status = target;
        updatedAt = now;
    }

    /** "  nguyễn   văn  an " thành "nguyễn văn an": bỏ khoảng trắng thừa để tìm theo tên không trượt. */
    static String normalizeName(String name) {
        return requireText(name, "fullName").replaceAll("\\s+", " ");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " không được để trống");
        }
        return value.strip();
    }

    public Long getId() {
        return id;
    }

    public String getCifNo() {
        return cifNo;
    }

    public String getFullName() {
        return fullName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getPhone() {
        return phone;
    }

    public CustomerStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
