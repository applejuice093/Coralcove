package coralcove.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CSVExporter {

    private CSVExporter() {
    }

    public static void write(Path file, List<String> columns, List<List<String>> rows) {
        StringBuilder out = new StringBuilder();
        out.append(line(columns)).append('\n');
        for (List<String> row : rows) {
            out.append(line(row)).append('\n');
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, out.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new AppException("Could not write " + file.getFileName() + ": " + ex.getMessage(), ex);
        }
    }

    private static String line(List<String> cells) {
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                row.append(',');
            }
            row.append(escape(cells.get(i)));
        }
        return row.toString();
    }

    /**
     * RFC 4180 escaping plus spreadsheet formula neutralisation.
     *
     * <p>Cells are quoted when they contain a comma, quote, CR or LF. Text
     * that a spreadsheet would execute as a formula (a leading {@code =},
     * {@code @}, tab, or a {@code +}/{@code -} that is not just a number or
     * phone number) is prefixed with an apostrophe, so a guest named
     * {@code =HYPERLINK(...)} cannot run anything when the export is opened
     * in Excel or Sheets.
     */
    static String escape(String value) {
        String text = value == null ? "" : value;
        if (looksLikeFormula(text)) {
            text = "'" + text;
        }
        boolean quote = text.contains(",") || text.contains("\"")
                || text.contains("\n") || text.contains("\r");
        text = text.replace("\"", "\"\"");
        return quote ? "\"" + text + "\"" : text;
    }

    private static boolean looksLikeFormula(String text) {
        if (text.isEmpty()) {
            return false;
        }
        char first = text.charAt(0);
        if (first == '=' || first == '@' || first == '\t' || first == '\r') {
            return true;
        }
        if (first == '+' || first == '-') {
            // "-250.00" or "+91 98765 43210" are data, not formulas.
            return !text.matches("[+-][0-9 .()-]*");
        }
        return false;
    }
}
