package com.emp.util;

import javax.swing.table.TableModel;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** RFC 4180 CSV exporter with UTF-8 BOM for clean spreadsheet import. */
public final class CsvExportUtil {
    private CsvExportUtil() {
    }

    public static String escapeCell(Object value) {
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value);
        boolean needsQuotes = text.contains(",") || text.contains("\"")
                || text.contains("\n") || text.contains("\r");
        if (!needsQuotes) {
            return text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    public static void exportTableModel(TableModel model, Path outputFile) throws IOException {
        if (model == null) {
            throw new IllegalArgumentException("TableModel must not be null");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            writer.write('\uFEFF');
            int colCount = model.getColumnCount();
            for (int c = 0; c < colCount; c++) {
                if (c > 0) writer.write(',');
                writer.write(escapeCell(model.getColumnName(c)));
            }
            writer.newLine();

            int rowCount = model.getRowCount();
            for (int r = 0; r < rowCount; r++) {
                for (int c = 0; c < colCount; c++) {
                    if (c > 0) writer.write(',');
                    writer.write(escapeCell(model.getValueAt(r, c)));
                }
                writer.newLine();
            }
        }
    }
}
