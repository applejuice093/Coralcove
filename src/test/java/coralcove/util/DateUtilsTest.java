package coralcove.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

public class DateUtilsTest {

    private static final LocalDate JAN_4 = LocalDate.of(2027, 1, 4);

    @Test
    public void parsesIsoAndDisplayFormats() {
        assertEquals(JAN_4, DateUtils.parse("2027-01-04"));
        assertEquals(JAN_4, DateUtils.parse("04-01-2027"));
        assertEquals(JAN_4, DateUtils.parse(" 2027-01-04T10:30:00 "));
    }

    @Test
    public void rejectsBadDatesWithAFriendlyMessage() {
        AppException ex = assertThrows(AppException.class, () -> DateUtils.parse("31-02-2027"));
        assertEquals("Enter a date as dd-MM-yyyy.", ex.getMessage());
        assertThrows(AppException.class, () -> DateUtils.parse(""));
        assertThrows(AppException.class, () -> DateUtils.parse("tomorrow"));
    }

    @Test
    public void displayFallsBackToTheRawText() {
        assertEquals("04-01-2027", DateUtils.display("2027-01-04"));
        assertEquals("not a date", DateUtils.display("not a date"));
        assertEquals("", DateUtils.display((String) null));
        assertEquals("", DateUtils.display((LocalDate) null));
        assertNull(DateUtils.iso(null));
        assertEquals("2027-01-04", DateUtils.iso(JAN_4));
    }

    @Test
    public void nightsCountsWholeDaysAndRejectsReversedStays() {
        assertEquals(1, DateUtils.nights(JAN_4, JAN_4.plusDays(1)));
        assertEquals(28, DateUtils.nights(LocalDate.of(2027, 2, 1), LocalDate.of(2027, 3, 1)));
        assertThrows(AppException.class, () -> DateUtils.nights(JAN_4, JAN_4));
        assertThrows(AppException.class, () -> DateUtils.nights(JAN_4, JAN_4.minusDays(1)));
        assertThrows(AppException.class, () -> DateUtils.nights(null, JAN_4));
    }

    @Test
    public void overlapTreatsCheckoutDayAsFree() {
        LocalDate in = JAN_4;
        LocalDate out = JAN_4.plusDays(3);
        // Back-to-back stays share a turnover day but do not overlap.
        assertFalse(DateUtils.overlaps(in, out, out, out.plusDays(2)));
        assertFalse(DateUtils.overlaps(in, out, in.minusDays(2), in));
        assertTrue(DateUtils.overlaps(in, out, in.plusDays(1), in.plusDays(2)));
        assertTrue(DateUtils.overlaps(in, out, in.minusDays(1), in.plusDays(1)));
    }
}
