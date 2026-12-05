package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {

        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");

        List<TaskResult<R>> results = new ArrayList<>();

        for (int i = 0; i < inputs.size(); i++) {
            try {
                R value = function.apply(inputs.get(i));
                results.add(TaskResult.success(i, value));
            } catch (Exception error) {
                results.add(TaskResult.failure(i, error));
            }
        }

        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {

        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");

        List<Future<TaskResult<R>>> futures = new ArrayList<>();

        for (int i = 0; i < inputs.size(); i++) {
            final int index = i;
            final T input = inputs.get(i);

            Callable<TaskResult<R>> task = () -> {
                try {
                    R value = function.apply(input);
                    return TaskResult.success(index, value);
                } catch (Exception error) {
                    return TaskResult.failure(index, error);
                }
            };

            futures.add(executor.submit(task));
        }

        List<TaskResult<R>> results = new ArrayList<>();

        for (int i = 0; i < futures.size(); i++) {
            try {
                results.add(futures.get(i).get());
            } catch (ExecutionException error) {
                Throwable cause = error.getCause();

                Exception taskError = cause instanceof Exception
                        ? (Exception) cause
                        : new Exception(cause);

                results.add(TaskResult.failure(i, taskError));
            }
        }

        return results;
    }
}
