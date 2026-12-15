package coralcove.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

public class ValidationUtilsTest {

    @Test
    public void requiredTrimsAndRejectsBlank() {
        assertEquals("Lagoon", ValidationUtils.required("  Lagoon ", "Zone"));
        AppException ex = assertThrows(AppException.class, () -> ValidationUtils.required("   ", "Zone"));
        assertEquals("Zone is required.", ex.getMessage());
        assertThrows(AppException.class, () -> ValidationUtils.required(null, "Zone"));
    }

    @Test
    public void usernameRules() {
        assertDoesNotThrow(() -> ValidationUtils.username("front.desk_01"));
        assertThrows(AppException.class, () -> ValidationUtils.username("ab"));
        assertThrows(AppException.class, () -> ValidationUtils.username("has space"));
        assertThrows(AppException.class, () -> ValidationUtils.username("x".repeat(31)));
    }

    @Test
    public void passwordNeedsLetterDigitAndSaneLength() {
        assertDoesNotThrow(() -> ValidationUtils.password("Coral2026"));
        assertThrows(AppException.class, () -> ValidationUtils.password("short1"));
        assertThrows(AppException.class, () -> ValidationUtils.password("onlyletters"));
        assertThrows(AppException.class, () -> ValidationUtils.password("12345678"));
        assertThrows(AppException.class, () -> ValidationUtils.password("a1".repeat(65)));
        assertDoesNotThrow(() -> ValidationUtils.password("a1".repeat(64)));
    }

    @Test
    public void emailIsOptionalButMustLookValid() {
        assertDoesNotThrow(() -> ValidationUtils.email("", false));
        assertDoesNotThrow(() -> ValidationUtils.email(" guest@coralcove.in ", true));
        assertThrows(AppException.class, () -> ValidationUtils.email("", true));
        assertThrows(AppException.class, () -> ValidationUtils.email("guest@", false));
        assertThrows(AppException.class, () -> ValidationUtils.email("a b@c.in", false));
        String tooLong = "a".repeat(250) + "@x.in";
        assertThrows(AppException.class, () -> ValidationUtils.email(tooLong, false));
    }

    @Test
    public void phoneAcceptsCommonFormatsOnly() {
        assertEquals("", ValidationUtils.phone("  ", "Phone"));
        assertEquals("+91 98765 43210", ValidationUtils.phone(" +91 98765 43210 ", "Phone"));
        assertEquals("(080) 2345-6789", ValidationUtils.phone("(080) 2345-6789", "Phone"));
        assertThrows(AppException.class, () -> ValidationUtils.phone("98765abc12", "Phone"));
        assertThrows(AppException.class, () -> ValidationUtils.phone("12345", "Phone"));
        assertThrows(AppException.class, () -> ValidationUtils.phone("1234567890123456", "Phone"));
        assertThrows(AppException.class, () -> ValidationUtils.phone("98+7654321", "Phone"));
    }

    @Test
    public void integerParsers() {
        assertEquals(3, ValidationUtils.positiveInt(" 3 ", "Qty"));
        assertEquals(0, ValidationUtils.nonNegativeInt("0", "Stock"));
        assertThrows(AppException.class, () -> ValidationUtils.positiveInt("0", "Qty"));
        assertThrows(AppException.class, () -> ValidationUtils.nonNegativeInt("-1", "Stock"));
        AppException ex = assertThrows(AppException.class, () -> ValidationUtils.positiveInt("2.5", "Qty"));
        assertEquals("Qty must be a whole number.", ex.getMessage());
    }

    @Test
    public void moneyRespectsZeroRule() {
        assertEquals(new BigDecimal("12.50"), ValidationUtils.money("12.5", "Rate", false));
        assertEquals(new BigDecimal("0.00"), ValidationUtils.money("0", "Discount", true));
        assertThrows(AppException.class, () -> ValidationUtils.money("0", "Rate", false));
        assertThrows(AppException.class, () -> ValidationUtils.money("-1", "Discount", true));
    }
}
