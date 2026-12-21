package edu.course.lab08;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Задача для одного файла: прочитать его и посчитать корректные записи.
// Формат как в ЛР 5: id;title;category;estimatedHours;status
// Если файл нельзя прочитать, IOException выбрасывается наружу,
// и BatchProcessor превращает его в TaskResult.failure.
public class CorrectRecordCounter implements TaskFunction<Path, Integer> {

    private static final String HEADER = "id;title;category;estimatedHours;status";
    private static final String[] STATUSES = {"TODO", "READY", "IN_PROGRESS", "DONE"};

    @Override
    public Integer apply(Path file) throws Exception {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).trim().equals(HEADER)) {
            throw new IllegalArgumentException("Wrong header in " + file);
        }

        int count = 0;
        for (int i = 1; i < lines.size(); i++) {
            if (isCorrect(lines.get(i))) {
                count++; // локальная переменная, у каждой задачи своя
            }
        }
        return count;
    }

    private boolean isCorrect(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 5) {
            return false;
        }
        for (String part : parts) {
            if (part.trim().isEmpty()) {
                return false;
            }
        }
        try {
            if (Integer.parseInt(parts[3].trim()) <= 0) {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        String status = parts[4].trim();
        for (String known : STATUSES) {
            if (known.equals(status)) {
                return true;
            }
        }
        return false;
    }
}
