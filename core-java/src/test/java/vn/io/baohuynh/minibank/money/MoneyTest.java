package vn.io.baohuynh.minibank.money;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyTest {

    // Lỗi 2 trong code cũ: gõ "1.000" thành 1 đồng.
    @Test
    void dotIsThousandsSeparatorLikeVietnamese() {
        assertEquals(new BigDecimal("1000"), Money.parseVnd("1.000"));
        assertEquals(new BigDecimal("1000000"), Money.parseVnd("1.000.000"));
    }

    @Test
    void acceptsCommaSpaceOrNoSeparator() {
        assertEquals(new BigDecimal("1000000"), Money.parseVnd("1,000,000"));
        assertEquals(new BigDecimal("1000000"), Money.parseVnd("1 000 000"));
        assertEquals(new BigDecimal("1000000"), Money.parseVnd("1000000"));
        assertEquals(new BigDecimal("1000000"), Money.parseVnd("  1000000  "));
    }

    @Test
    void rejectsFractionOfDong() {
        assertThrows(IllegalArgumentException.class, () -> Money.parseVnd("1000.50"));
        assertThrows(IllegalArgumentException.class, () -> Money.parseVnd("1000,5"));
    }

    @Test
    void rejectsWrongGroupingOrMixedSeparators() {
        assertThrows(IllegalArgumentException.class, () -> Money.parseVnd("1.00.000"));
        assertThrows(IllegalArgumentException.class, () -> Money.parseVnd("1.000,000"));
    }

    @Test
    void rejectsNegativeTextAndBlank() {
        assertThrows(IllegalArgumentException.class, () -> Money.parseVnd("-500"));
        assertThrows(IllegalArgumentException.class, () -> Money.parseVnd("abc"));
        assertThrows(IllegalArgumentException.class, () -> Money.parseVnd(""));
        assertThrows(IllegalArgumentException.class, () -> Money.parseVnd(null));
    }

    @Test
    void requirePositiveVndNormalizesScale() {
        // "1000.00" có scale 2 nhưng không có phần lẻ thật, nên được chấp nhận và đưa
        // về scale 0.
        assertEquals(new BigDecimal("1000"), Money.requirePositiveVnd(new BigDecimal("1000.00")));
    }

    @Test
    void formatsVietnameseStyle() {
        assertEquals("1.000.000 đ", Money.format(new BigDecimal("1000000")));
        assertEquals("0 đ", Money.format(BigDecimal.ZERO));
        assertEquals("55.553 đ", Money.format(new BigDecimal("55553")));
    }
}
