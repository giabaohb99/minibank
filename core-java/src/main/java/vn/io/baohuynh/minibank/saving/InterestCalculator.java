package vn.io.baohuynh.minibank.saving;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import vn.io.baohuynh.minibank.money.Money;

/**
 * Tính lãi tiền gửi có kỳ hạn, trả lãi cuối kỳ.
 *
 * Công thức theo Thông tư 14/2017/TT-NHNN, với số dư không đổi suốt kỳ:
 *   lãi = gốc × lãi suất năm × số ngày thực gửi / 365
 * Làm tròn một lần duy nhất ở cuối, HALF_UP đến đồng.
 *
 * Class này là "hàm thuần": cùng đầu vào thì luôn ra cùng kết quả.
 * Nó không đọc đồng hồ (LocalDate.now()), không đọc bàn phím, không in ra màn hình,
 * nên viết test được.
 */
public class InterestCalculator {

    private static final BigDecimal DAYS_IN_YEAR = BigDecimal.valueOf(365);

    public SavingQuote quote(BigDecimal principal, SavingTerm term, LocalDate startDate) {
        BigDecimal validPrincipal = Money.requirePositiveVnd(principal);
        Objects.requireNonNull(term, "Chưa chọn kỳ hạn");
        Objects.requireNonNull(startDate, "Chưa có ngày gửi");

        LocalDate maturityDate = startDate.plusMonths(term.getMonths());
        long days = ChronoUnit.DAYS.between(startDate, maturityDate);

        // Nhân hết trước, chia một lần ở cuối: chỉ làm tròn đúng một lần.
        BigDecimal interest = validPrincipal
                .multiply(term.getAnnualRate())
                .multiply(BigDecimal.valueOf(days))
                .divide(DAYS_IN_YEAR, Money.VND_SCALE, Money.ROUNDING);

        return new SavingQuote(validPrincipal, term, startDate, maturityDate, days, interest);
    }
}
