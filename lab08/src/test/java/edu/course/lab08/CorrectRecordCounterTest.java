package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Вариант программной инженерии: несколько файлов обрабатываются независимо.
class CorrectRecordCounterTest {

    private static final String HEADER = "id;title;category;estimatedHours;status";

    @TempDir
    Path tempDir;

    private Path writeFile(String name, String... rows) throws IOException {
        Path file = tempDir.resolve(name);
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (String row : rows) {
            lines.add(row);
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void countsCorrectRecordsInSeveralFiles() throws IOException, InterruptedException {
        Path good = writeFile("good.txt",
                "T-1;Релиз;backend;8;READY",
                "T-2;Форма;frontend;3;TODO");
        Path mixed = writeFile("mixed.txt",
                "T-3;Задача;backend;x;READY",   // не число
                "T-4;Задача;backend;2;UNKNOWN", // неизвестный статус
                "T-5;Задача;backend;2;DONE");   // ок
        Path missing = tempDir.resolve("missing.txt");

        List<Path> files = List.of(good, mixed, missing);
        BatchProcessor<Path, Integer> processor = new BatchProcessor<>();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(files, new CorrectRecordCounter(), executor);

            assertEquals(3, results.size());
            assertEquals(2, results.get(0).value());
            assertEquals(1, results.get(1).value());
            assertFalse(results.get(2).isSuccess());
            assertInstanceOf(NoSuchFileException.class, results.get(2).error());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void sequentialAndConcurrentGiveSameValues() throws IOException, InterruptedException {
        Path first = writeFile("a.txt", "T-1;A;backend;1;TODO");
        Path second = writeFile("b.txt", "T-2;B;backend;1;TODO", "T-3;C;backend;1;DONE");
        List<Path> files = List.of(first, second);
        BatchProcessor<Path, Integer> processor = new BatchProcessor<>();

        List<TaskResult<Integer>> sequential = processor.processSequentially(files, new CorrectRecordCounter());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> concurrent =
                    processor.processConcurrently(files, new CorrectRecordCounter(), executor);
            for (int i = 0; i < files.size(); i++) {
                assertTrue(concurrent.get(i).isSuccess());
                assertEquals(sequential.get(i).value(), concurrent.get(i).value());
            }
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void wrongHeaderIsFailure() throws IOException {
        Path file = tempDir.resolve("bad-header.txt");
        Files.write(file, List.of("id;name", "T-1;A"), StandardCharsets.UTF_8);

        List<TaskResult<Integer>> results =
                new BatchProcessor<Path, Integer>().processSequentially(List.of(file), new CorrectRecordCounter());

        assertFalse(results.get(0).isSuccess());
    }
}
