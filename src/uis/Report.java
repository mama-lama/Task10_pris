package uis;

import java.time.LocalDate;
import java.util.*;

public class Report {
    private final List<String> lines;

    public Report(String title) {
        lines = new ArrayList<>();
        lines.add(title);
    }

    public void addLine(String line) {
        lines.add(line);
    }

    public String text() {
        return String.join(System.lineSeparator(), lines);
    }

    public String save() {
        try {
            var folder = java.nio.file.Files.createDirectories(java.nio.file.Path.of("reports"));
            var file = java.nio.file.Files.createTempFile(folder, "report-", ".txt");
            java.nio.file.Files.writeString(file, text());
            return file.toString();
        } catch (java.io.IOException ex) {
            throw new IllegalArgumentException("Не удалось сохранить отчёт: " + ex.getMessage(), ex);
        }
    }
}
