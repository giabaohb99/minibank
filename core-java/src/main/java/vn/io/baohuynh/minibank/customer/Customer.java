package vn.io.baohuynh.minibank.customer;

/**
 * Khách hàng: một người. Một khách hàng có thể có nhiều tài khoản,
 * nên số dư không nằm ở đây mà nằm ở Account.
 */
public class Customer {

    private final String fullName;

    public Customer(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Họ tên không được để trống");
        }
        this.fullName = fullName.strip();
    }

    public String getFullName() {
        return fullName;
    }
}
