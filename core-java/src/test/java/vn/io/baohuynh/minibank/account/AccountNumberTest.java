package vn.io.baohuynh.minibank.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Bài 3, nhiệm vụ 1: số tài khoản là một giá trị.
 * Quy tắc: đúng 9 chữ số. Hai object cùng dãy số thì equals nhau và có cùng hashCode.
 */
class AccountNumberTest {

    @Test
    void validNumberKeepsItsDigits() {
        AccountNumber number = new AccountNumber("100000001");

        assertEquals("100000001", number.value());
    }

    // Mỗi giá trị trong danh sách chạy thành một test riêng.
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "10000000", "1000000011", "10000000a", "100.000.001", " 100000001" })
    void invalidNumberIsRejected(String value) {
        assertThrows(IllegalArgumentException.class, () -> new AccountNumber(value));
    }

    @Test
    void rejectionMessageExplainsTheRule() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new AccountNumber("12345"));

        assertEquals("Số tài khoản phải gồm đúng 9 chữ số: 12345", error.getMessage());
    }

    @Test
    void sameDigitsAreEqual() {
        AccountNumber first = new AccountNumber("100000001");
        AccountNumber second = new AccountNumber("100000001");

        assertNotSame(first, second); // hai object khác nhau trên heap...
        assertEquals(first, second); // ...nhưng bằng nhau về giá trị
        assertEquals(second, first);
    }

    @Test
    void differentDigitsAreNotEqual() {
        assertNotEquals(new AccountNumber("100000001"), new AccountNumber("100000002"));
    }

    @Test
    void notEqualToNullOrToAString() {
        AccountNumber number = new AccountNumber("100000001");

        assertFalse(number.equals(null));
        assertFalse(number.equals("100000001"));
    }

    @Test
    void equalNumbersHaveTheSameHashCode() {
        AccountNumber first = new AccountNumber("100000001");
        AccountNumber second = new AccountNumber("100000001");

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void hashSetKeepsOnlyOneOfTwoEqualNumbers() {
        Set<AccountNumber> numbers = new HashSet<>();
        numbers.add(new AccountNumber("100000001"));
        numbers.add(new AccountNumber("100000001"));

        assertEquals(1, numbers.size());
        assertTrue(numbers.contains(new AccountNumber("100000001")));
    }

    @Test
    void hashMapFindsValueByAnEqualKey() {
        Map<AccountNumber, String> owners = new HashMap<>();
        owners.put(new AccountNumber("100000001"), "Nguyễn Văn An");

        assertEquals("Nguyễn Văn An", owners.get(new AccountNumber("100000001")));
    }

    @Test
    void toStringIsJustTheDigits() {
        assertEquals("100000001", new AccountNumber("100000001").toString());
    }
}
