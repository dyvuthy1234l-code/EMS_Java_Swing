package com.emp.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.table.DefaultTableModel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CsvExportUtilTest {

    @Test
    void escapesCommasQuotesAndNewlinesPerRfc4180() {
        assertEquals("plain", CsvExportUtil.escapeCell("plain"));
        assertEquals("", CsvExportUtil.escapeCell(null));
        assertEquals("\"Phnom Penh, KH\"", CsvExportUtil.escapeCell("Phnom Penh, KH"));
        assertEquals("\"He said \"\"Hi\"\"\"", CsvExportUtil.escapeCell("He said \"Hi\""));
    }

    @Test
    void exportsTableModelWithUtf8Bom(@TempDir Path tempDir) throws Exception {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Code", "Name", "Note"}, 0);
        model.addRow(new Object[]{"EMP001", "Dy Vuthy", "Senior, Lead"});
        model.addRow(new Object[]{"EMP002", "Sophea Chan", "Quoted \"Design\""});

        Path out = tempDir.resolve("report.csv");
        CsvExportUtil.exportTableModel(model, out);

        String content = Files.readString(out, StandardCharsets.UTF_8);
        assertTrue(content.startsWith("\uFEFFCode,Name,Note"));
        assertTrue(content.contains("EMP001,Dy Vuthy,\"Senior, Lead\""));
        assertTrue(content.contains("EMP002,Sophea Chan,\"Quoted \"\"Design\"\"\""));
    }
}
