package coralcove.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

public class MoneyTest {

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }

    @Test
    public void ofRoundsHalfUpToPaise() {
        assertEquals(d("10.13"), Money.of("10.125"));
        assertEquals(d("10.12"), Money.of("10.124"));
        assertEquals(d("0.00"), Money.of("  "));
        assertEquals(d("0.00"), Money.of(null));
    }

    @Test
    public void ofAcceptsRupeePrefixesAndGroupingCommas() {
        assertEquals(d("1250.50"), Money.of("1,250.50"));
        assertEquals(d("125000.00"), Money.of("\u20B91,25,000"));
        assertEquals(d("1250.00"), Money.of("Rs. 1250"));
        assertEquals(d("1250.00"), Money.of("rs1250"));
        assertEquals(d("99.00"), Money.of("INR 99"));
    }

    @Test
    public void ofRejectsGarbage() {
        AppException ex = assertThrows(AppException.class, () -> Money.of("twelve"));
        assertEquals("Enter a valid amount.", ex.getMessage());
        assertThrows(AppException.class, () -> Money.of("12.5.0"));
    }

    @Test
    public void storeAndParseRoundTrip() {
        assertEquals("1250.50", Money.store(d("1250.5")));
        assertEquals("0.00", Money.store(null));
        assertEquals(d("1250.50"), Money.parse(Money.store(d("1250.5"))));
        assertEquals(d("0.00"), Money.parse(""));
        assertThrows(AppException.class, () -> Money.parse("corrupt"));
    }

    @Test
    public void arithmeticStaysAtScaleTwo() {
        assertEquals(d("30.30"), Money.add(d("10.10"), d("20.2")));
        assertEquals(d("10.10"), Money.add(null, d("10.1")));
        assertEquals(d("37.50"), Money.multiply(d("12.50"), 3));
        assertThrows(AppException.class, () -> Money.multiply(d("1"), -1));
        // 18% GST on 999.99 = 179.9982 -> 180.00
        assertEquals(d("180.00"), Money.percent(d("999.99"), d("18")));
    }

    @Test
    public void doubleOverloadIsRefused() {
        assertThrows(UnsupportedOperationException.class, () -> Money.of(1.5));
    }

    @Test
    public void currencyFormattingUsesGroupingAndTwoDecimals() {
        assertEquals("\u20B91,250.50", CurrencyUtils.format(d("1250.5")));
        assertEquals("Rs. 0.00", CurrencyUtils.formatPlain(null));
        assertEquals("Rs. 1,000,000.00", CurrencyUtils.formatPlain(d("1000000")));
    }
}
