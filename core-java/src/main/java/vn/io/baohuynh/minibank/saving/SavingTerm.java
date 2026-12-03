package vn.io.baohuynh.minibank.saving;

import java.math.BigDecimal;

/**
 * Các kỳ hạn tiết kiệm MiniBank đang bán.
 * Lãi suất năm lưu dạng TỶ LỆ (0.062 là 6,2%/năm), theo quy ước ở Bài 1, mục B.8.
 */
public enum SavingTerm {
    MONTHS_6(6, new BigDecimal("0.050")),
    MONTHS_12(12, new BigDecimal("0.062")),
    MONTHS_24(24, new BigDecimal("0.068"));

    private final int months;
    private final BigDecimal annualRate;

    SavingTerm(int months, BigDecimal annualRate) {
        this.months = months;
        this.annualRate = annualRate;
    }

    public int getMonths() {
        return months;
    }

    public BigDecimal getAnnualRate() {
        return annualRate;
    }

    /** 0.062 thành "6.2%". Chỉ dùng để hiển thị. */
    public String annualRatePercent() {
        return annualRate.movePointRight(2).stripTrailingZeros().toPlainString() + "%";
    }
}
