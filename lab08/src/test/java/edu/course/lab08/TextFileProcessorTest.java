package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class TextFileProcessorTest {

    @TempDir
    Path tempDir;

    @Test
    void countsNonEmptyLinesInFile() throws IOException {
        Path file = tempDir.resolve("first.txt");

        Files.write(file, Arrays.asList(
                "Ivanov",
                "Petrov",
                "",
                "Sidorov"
        ), StandardCharsets.UTF_8);

        TextFileProcessor processor = new TextFileProcessor();

        assertEquals(3, processor.countValidRecords(file.toString()));
    }

    @Test
    void processesSeveralFilesAndKeepsErrorForMissingFile()
            throws InterruptedException, IOException {

        Path firstFile = tempDir.resolve("first.txt");
        Path secondFile = tempDir.resolve("second.txt");
        Path missingFile = tempDir.resolve("missing.txt");

        Files.write(firstFile, Arrays.asList(
                "First record",
                "Second record"
        ), StandardCharsets.UTF_8);

        Files.write(secondFile, Arrays.asList(
                "Third record",
                "",
                "Fourth record",
                "Fifth record"
        ), StandardCharsets.UTF_8);

        List<String> files = Arrays.asList(
                firstFile.toString(),
                missingFile.toString(),
                secondFile.toString()
        );

        BatchProcessor<String, Integer> batchProcessor =
                new BatchProcessor<>();

        TextFileProcessor textFileProcessor = new TextFileProcessor();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Integer>> results =
                    batchProcessor.processConcurrently(
                            files,
                            textFileProcessor::countValidRecords,
                            executor
                    );

            assertEquals(3, results.size());

            assertTrue(results.get(0).isSuccess());
            assertEquals(2, results.get(0).value());

            assertFalse(results.get(1).isSuccess());
            assertNotNull(results.get(1).error());

            assertTrue(results.get(2).isSuccess());
            assertEquals(3, results.get(2).value());

            assertEquals(0, results.get(0).index());
            assertEquals(1, results.get(1).index());
            assertEquals(2, results.get(2).index());

        } finally {
            executor.shutdown();
        }

        assertTrue(executor.isShutdown());
    }
}
