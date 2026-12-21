package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Обрабатывает список входных элементов последовательно или через executor. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        checkArguments(inputs, function);

        List<TaskResult<R>> results = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            try {
                R value = function.apply(inputs.get(i));
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                // ошибка одного элемента не мешает остальным
                results.add(TaskResult.failure(i, e));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        checkArguments(inputs, function);
        if (executor == null) {
            throw new IllegalArgumentException("executor не может быть null");
        }

        // 1. Отправляем задачи и сохраняем futures в том же порядке, что и вход.
        //    Каждая задача только возвращает значение, в общий список она ничего не пишет.
        List<Future<R>> futures = new ArrayList<>();
        for (T input : inputs) {
            Callable<R> task = () -> function.apply(input);
            futures.add(executor.submit(task));
        }

        // 2. Собираем результаты по порядку. get() ждет завершения конкретной задачи,
        //    поэтому порядок результата не зависит от того, какая задача закончилась раньше.
        List<TaskResult<R>> results = new ArrayList<>();
        for (int i = 0; i < futures.size(); i++) {
            try {
                R value = futures.get(i).get(); // InterruptedException пробрасываем дальше
                results.add(TaskResult.success(i, value));
            } catch (ExecutionException e) {
                // настоящая ошибка задачи лежит внутри ExecutionException
                Throwable cause = e.getCause();
                if (cause instanceof Exception) {
                    results.add(TaskResult.failure(i, (Exception) cause));
                } else {
                    // Error (например, OutOfMemoryError) не превращаем в обычный результат
                    throw new IllegalStateException("Task " + i + " failed with error", cause);
                }
            }
        }

        // executor не закрываем: им владеет тот, кто его создал
        return results;
    }

    private void checkArguments(List<T> inputs, TaskFunction<T, R> function) {
        if (inputs == null) {
            throw new IllegalArgumentException("inputs не может быть null");
        }
        if (function == null) {
            throw new IllegalArgumentException("function не может быть null");
        }
    }
}
