package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Подготовительная часть: три Callable через executor из двух потоков.
class ExecutorBasicsTest {

    @Test
    void collectsResultsInSubmitOrder() throws InterruptedException, ExecutionException {
        Callable<Integer> first = () -> 10;
        Callable<Integer> second = () -> 20;
        Callable<Integer> third = () -> 30;

        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Integer> results = new ArrayList<>();
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            futures.add(executor.submit(first));
            futures.add(executor.submit(second));
            futures.add(executor.submit(third));

            for (Future<Integer> future : futures) {
                results.add(future.get());
            }
        } finally {
            executor.shutdown(); // владелец executor закрывает его в любом случае
        }

        assertEquals(List.of(10, 20, 30), results);
        assertTrue(executor.isShutdown());
    }
}
