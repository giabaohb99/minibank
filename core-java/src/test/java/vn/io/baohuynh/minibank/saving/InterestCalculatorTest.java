package vn.io.baohuynh.minibank.saving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class InterestCalculatorTest {

    private final InterestCalculator calculator = new InterestCalculator();
    // Ngày gửi cố định, nên ngày nào chạy test cũng ra cùng kết quả.
    private final LocalDate startDate = LocalDate.of(2026, 12, 3);
    private final BigDecimal principal = new BigDecimal("100000000");

    // Lỗi 4 trong code cũ: kỳ hạn 12 tháng bị tính lãi nhập gốc hàng tháng, ra 6.379.239,61 đ.
    // Đúng: trả lãi cuối kỳ, 100.000.000 × 6,2% × 365 / 365 = 6.200.000 đ.
    @Test
    void twelveMonthTermPaysSimpleInterestAtMaturity() {
        SavingQuote quote = calculator.quote(principal, SavingTerm.MONTHS_12, startDate);

        assertEquals(LocalDate.of(2027, 12, 3), quote.maturityDate());
        assertEquals(365, quote.days());
        assertEquals(new BigDecimal("6200000"), quote.interest());
        assertEquals(new BigDecimal("106200000"), quote.maturityAmount());
    }

    // 03/12/2026 đến 03/06/2027 là 182 ngày thật, không phải 6 × 30 = 180.
    // 100.000.000 × 5% × 182 / 365 = 2.493.150,68... làm tròn HALF_UP thành 2.493.151.
    @Test
    void sixMonthTermCountsActualDaysAndRoundsHalfUp() {
        SavingQuote quote = calculator.quote(principal, SavingTerm.MONTHS_6, startDate);

        assertEquals(182, quote.days());
        assertEquals(new BigDecimal("2493151"), quote.interest());
    }

    // Kỳ 24 tháng đi qua năm nhuận 2028 (có ngày 29/02), nên là 731 ngày.
    // 100.000.000 × 6,8% × 731 / 365 = 13.618.630,13... làm tròn thành 13.618.630.
    @Test
    void twentyFourMonthTermIncludesLeapDay() {
        SavingQuote quote = calculator.quote(principal, SavingTerm.MONTHS_24, startDate);

        assertEquals(731, quote.days());
        assertEquals(new BigDecimal("13618630"), quote.interest());
    }

    @Test
    void rejectsZeroPrincipal() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.quote(BigDecimal.ZERO, SavingTerm.MONTHS_12, startDate));
    }
}
