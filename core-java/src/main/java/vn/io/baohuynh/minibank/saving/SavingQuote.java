package vn.io.baohuynh.minibank.saving;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Kết quả dự tính một sổ tiết kiệm. Chỉ chứa dữ liệu, không thay đổi được sau khi tạo.
 * record (Java 16+) tự sinh constructor, getter, equals, hashCode, toString. Học kỹ ở Bài 3.
 */
public record SavingQuote(
        BigDecimal principal,
        SavingTerm term,
        LocalDate startDate,
        LocalDate maturityDate,
        long days,
        BigDecimal interest) {

    /** Số tiền nhận khi đáo hạn: gốc + lãi. */
    public BigDecimal maturityAmount() {
        return principal.add(interest);
    }
}
