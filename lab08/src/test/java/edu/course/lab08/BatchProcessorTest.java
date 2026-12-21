package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    // удваивает число, для 0 выбрасывает ошибку
    private final TaskFunction<Integer, Integer> doubleOrFail = x -> {
        if (x == 0) {
            throw new IllegalArgumentException("zero is not allowed");
        }
        return x * 2;
    };

    // --- последовательная версия ---

    @Test
    void sequentialEmptyInput() {
        assertTrue(processor.processSequentially(new ArrayList<>(), doubleOrFail).isEmpty());
    }

    @Test
    void sequentialSuccessInOrder() {
        List<TaskResult<Integer>> results = processor.processSequentially(List.of(1, 2, 3), doubleOrFail);

        assertEquals(3, results.size());
        for (int i = 0; i < results.size(); i++) {
            assertEquals(i, results.get(i).index());
            assertTrue(results.get(i).isSuccess());
        }
        assertEquals(2, results.get(0).value());
        assertEquals(4, results.get(1).value());
        assertEquals(6, results.get(2).value());
    }

    @Test
    void sequentialOneErrorKeepsOthers() {
        List<TaskResult<Integer>> results = processor.processSequentially(List.of(1, 0, 3), doubleOrFail);

        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
        assertTrue(results.get(2).isSuccess());
        assertEquals(6, results.get(2).value());
    }

    // --- конкурентная версия ---

    @Test
    void concurrentEmptyInput() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(new ArrayList<>(), doubleOrFail, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentSeveralSuccesses() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(5, 6, 7, 8), doubleOrFail, executor);

            assertEquals(4, results.size());
            assertEquals(10, results.get(0).value());
            assertEquals(12, results.get(1).value());
            assertEquals(14, results.get(2).value());
            assertEquals(16, results.get(3).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentKeepsOrderWhenFirstTaskFinishesLast() throws InterruptedException {
        // Первая задача ждет, пока не закончится последняя.
        // Так первая точно завершится позже всех, без Thread.sleep.
        CountDownLatch lastFinished = new CountDownLatch(1);
        TaskFunction<Integer, Integer> function = x -> {
            if (x == 1) {
                // ждем не больше 5 секунд, чтобы тест не завис навсегда
                if (!lastFinished.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("timeout");
                }
            }
            if (x == 3) {
                lastFinished.countDown();
            }
            return x * 10;
        };

        ExecutorService executor = Executors.newFixedThreadPool(3); // потоков хватает на все задачи
        try {
            List<TaskResult<Integer>> results =
                    new BatchProcessor<Integer, Integer>().processConcurrently(List.of(1, 2, 3), function, executor);

            assertEquals(10, results.get(0).value());
            assertEquals(20, results.get(1).value());
            assertEquals(30, results.get(2).value());
            assertEquals(0, results.get(0).index());
            assertEquals(2, results.get(2).index());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentOneErrorKeepsOthers() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 0, 3), doubleOrFail, executor);

            assertTrue(results.get(0).isSuccess());
            assertEquals(2, results.get(0).value());
            assertFalse(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            // в failure лежит исходное исключение, а не ExecutionException
            assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
            assertTrue(results.get(2).isSuccess());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void inputIsNotChanged() throws InterruptedException {
        List<Integer> inputs = new ArrayList<>(List.of(3, 0, 1));
        List<Integer> copy = new ArrayList<>(inputs);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processSequentially(inputs, doubleOrFail);
            processor.processConcurrently(inputs, doubleOrFail, executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(copy, inputs);
    }

    @Test
    void processorDoesNotShutDownExecutorButOwnerDoes() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(List.of(1, 2), doubleOrFail, executor);
            assertFalse(executor.isShutdown()); // BatchProcessor executor не закрыл
        } finally {
            executor.shutdown(); // закрывает владелец
        }
        assertTrue(executor.isShutdown());
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }
}
