package vn.io.baohuynh.minibank.shared.privacy;

/**
 * Che dữ liệu nhạy cảm trước khi trả ra API hoặc ghi log (tình huống T13).
 * Che ở MỘT chỗ để mọi module dùng cùng một cách, không mỗi nơi che một kiểu.
 */
public final class Masking {

    private Masking() {
    }

    /** CCCD 12 số: giữ 4 số đầu (mã tỉnh + giới tính) và 2 số cuối. 079123456734 thành 0791******34. */
    public static String nationalId(String value) {
        return keepEnds(value, 4, 2);
    }

    /** Số điện thoại: giữ 3 số đầu và 3 số cuối. 0901234567 thành 090****567. */
    public static String phone(String value) {
        return keepEnds(value, 3, 3);
    }

    private static String keepEnds(String value, int head, int tail) {
        if (value == null || value.length() <= head + tail) {
            return "***";                     // quá ngắn thì che hết, không đoán
        }
        return value.substring(0, head) + "*".repeat(value.length() - head - tail)
                + value.substring(value.length() - tail);
    }
}
