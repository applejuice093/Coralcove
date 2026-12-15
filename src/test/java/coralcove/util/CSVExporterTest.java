package coralcove.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class CSVExporterTest {

    @Test
    public void plainCellsAreLeftAlone() {
        assertEquals("Lagoon Villa", CSVExporter.escape("Lagoon Villa"));
        assertEquals("", CSVExporter.escape(null));
        assertEquals("1250.00", CSVExporter.escape("1250.00"));
    }

    @Test
    public void quotesCommasQuotesAndLineBreaks() {
        assertEquals("\"Rao, Sunita\"", CSVExporter.escape("Rao, Sunita"));
        assertEquals("\"6\"\" bed\"", CSVExporter.escape("6\" bed"));
        assertEquals("\"line1\nline2\"", CSVExporter.escape("line1\nline2"));
        assertEquals("\"line1\rline2\"", CSVExporter.escape("line1\rline2"));
    }

    @Test
    public void neutralisesFormulaLookingCells() {
        assertEquals("'=1+1", CSVExporter.escape("=1+1"));
        assertEquals("'@SUM(A1:A2)", CSVExporter.escape("@SUM(A1:A2)"));
        assertEquals("'+cmd|' /C calc'!A0", CSVExporter.escape("+cmd|' /C calc'!A0"));
        assertEquals("\"'=HYPERLINK(\"\"http://x\"\",\"\"y\"\")\"",
                CSVExporter.escape("=HYPERLINK(\"http://x\",\"y\")"));
    }

    @Test
    public void keepsNegativeAmountsAndPhoneNumbersReadable() {
        assertEquals("-250.00", CSVExporter.escape("-250.00"));
        assertEquals("+91 98765 43210", CSVExporter.escape("+91 98765 43210"));
        assertEquals("+1 (555) 010-2000", CSVExporter.escape("+1 (555) 010-2000"));
    }

    @Test
    public void writesHeaderAndRowsAsUtf8(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("nested").resolve("report.csv");
        CSVExporter.write(file, List.of("Guest", "Total"),
                List.of(List.of("Priyā, P", "₹1,000.00"), Arrays.asList(null, "0.00")));
        String csv = Files.readString(file, StandardCharsets.UTF_8);
        assertEquals("Guest,Total\n\"Priyā, P\",\"₹1,000.00\"\n,0.00\n", csv);
    }
}
