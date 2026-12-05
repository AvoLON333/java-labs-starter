package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor =
            new BatchProcessor<>();

    @Test
    void emptyInputReturnsEmptyList() {
        List<TaskResult<Integer>> results =
                processor.processSequentially(
                        Arrays.asList(),
                        number -> number * 2
                );

        assertTrue(results.isEmpty());
    }

    @Test
    void sequentialProcessingReturnsCorrectResults() {
        List<Integer> inputs = Arrays.asList(10, 20, 30);

        List<TaskResult<Integer>> results =
                processor.processSequentially(
                        inputs,
                        number -> number * 2
                );

        assertEquals(3, results.size());
        assertEquals(20, results.get(0).value());
        assertEquals(40, results.get(1).value());
        assertEquals(60, results.get(2).value());
    }

    @Test
    void errorInOneElementDoesNotStopOtherTasks() {
        List<Integer> inputs = Arrays.asList(10, 0, 30);

        List<TaskResult<Integer>> results =
                processor.processSequentially(
                        inputs,
                        number -> {
                            if (number == 0) {
                                throw new IllegalArgumentException("Invalid number");
                            }
                            return 100 / number;
                        }
                );

        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertTrue(results.get(2).isSuccess());

        assertEquals(10, results.get(0).value());
        assertNotNull(results.get(1).error());
        assertEquals(3, results.get(2).value());
    }

    @Test
    void inputListIsNotChanged() {
        List<Integer> inputs = Arrays.asList(10, 20, 30);
        List<Integer> original = Arrays.asList(10, 20, 30);

        processor.processSequentially(inputs, number -> number * 2);

        assertEquals(original, inputs);
    }

    @Test
    void concurrentProcessingPreservesInputOrder()
            throws InterruptedException {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            CountDownLatch secondTaskFinished = new CountDownLatch(1);

            List<Integer> inputs = Arrays.asList(1, 2);

            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            inputs,
                            number -> {
                                if (number == 1) {
                                    secondTaskFinished.await();
                                    return 10;
                                }

                                secondTaskFinished.countDown();
                                return 20;
                            },
                            executor
                    );

            assertEquals(2, results.size());
            assertEquals(0, results.get(0).index());
            assertEquals(1, results.get(1).index());
            assertEquals(10, results.get(0).value());
            assertEquals(20, results.get(1).value());

        } finally {
            executor.shutdown();
        }

        assertTrue(executor.isShutdown());
    }

    @Test
    void concurrentProcessingKeepsSuccessfulResultsAfterError()
            throws InterruptedException {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<Integer> inputs = Arrays.asList(10, 0, 20);

            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            inputs,
                            number -> {
                                if (number == 0) {
                                    throw new IllegalArgumentException("Invalid number");
                                }
                                return 100 / number;
                            },
                            executor
                    );

            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertTrue(results.get(2).isSuccess());

            assertEquals(10, results.get(0).value());
            assertNotNull(results.get(1).error());
            assertEquals(5, results.get(2).value());

        } finally {
            executor.shutdown();
        }
    }
}
