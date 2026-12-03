package vn.io.baohuynh.minibank.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Mọi quy tắc về tiền VND của MiniBank nằm ở một chỗ duy nhất này:
 * scale, cách làm tròn, cách đọc số tiền người dùng gõ, cách hiển thị.
 */
public final class Money {

    /**
     * VND không có đơn vị nhỏ hơn đồng, nên số tiền luôn có 0 chữ số sau dấu phẩy.
     */
    public static final int VND_SCALE = 0;

    /** Quy định của MiniBank: lãi làm tròn HALF_UP đến đồng. */
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    // Chấp nhận "1000000", hoặc nhóm 3 chữ số ngăn bởi cùng một ký tự: "1.000.000",
    // "1,000,000", "1 000 000".
    // ([.,\s]) bắt ký tự ngăn cách đầu tiên, \1 bắt các nhóm sau phải dùng đúng ký
    // tự đó.
    private static final Pattern VND_INPUT = Pattern.compile("\\d+|\\d{1,3}([.,\\s])\\d{3}(\\1\\d{3})*");

    // Class chỉ chứa hàm static, không cho tạo đối tượng.
    private Money() {
    }

    /**
     * Đọc chuỗi người dùng gõ thành số tiền VND.
     * Dấu "." hoặc "," được hiểu là dấu ngăn cách hàng nghìn, như cách người Việt
     * viết.
     * Không chấp nhận phần lẻ (ví dụ "1000.50"), số âm, chữ.
     */
    public static BigDecimal parseVnd(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Chưa nhập số tiền");
        }
        String trimmed = text.strip();
        if (!VND_INPUT.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "'" + trimmed + "' không phải số tiền VND hợp lệ. Ví dụ đúng: 1000000 hoặc 1.000.000");
        }
        return new BigDecimal(trimmed.replaceAll("[.,\\s]", ""));
    }

    /**
     * Kiểm tra một số tiền dùng được cho giao dịch: khác null, lớn hơn 0, không có
     * phần lẻ dưới 1 đồng.
     * Trả về số tiền đã chuẩn hóa về scale 0.
     */
    public static BigDecimal requirePositiveVnd(BigDecimal amount) {
        Objects.requireNonNull(amount, "Số tiền không được null");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Số tiền phải lớn hơn 0, nhận được: " + amount.toPlainString());
        }
        try {
            // UNNECESSARY: nếu phải làm tròn (tức là có phần lẻ) thì ném lỗi, không tự làm
            // tròn hộ.
            return amount.setScale(VND_SCALE, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Tiền VND không có phần lẻ dưới 1 đồng: " + amount.toPlainString());
        }
    }

    /** Hiển thị kiểu Việt Nam: 1000000 thành "1.000.000 đ". */
    public static String format(BigDecimal amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
        return formatter.format(amount) + " đ";
    }
}
