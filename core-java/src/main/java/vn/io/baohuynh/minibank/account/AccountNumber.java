package vn.io.baohuynh.minibank.account;

/**
 * Số tài khoản: đúng 9 chữ số, ví dụ 100000001.
 * Hai object có cùng dãy số là cùng một số tài khoản.
 */
public final class AccountNumber {

    private final String value;

    public AccountNumber(String value) {
        // Bài 3, nhiệm vụ 1: kiểm tra value hợp lệ trước khi gán.
        this.value = value;
    }

    public String value() {
        return value;
    }

    // Bài 3, nhiệm vụ 1: viết equals, hashCode và toString.
    // Đọc yêu cầu ở docs/giao-an/gd1/bai-03-bo-nho-tham-chieu-string-equals.md, mục C.4.
}
