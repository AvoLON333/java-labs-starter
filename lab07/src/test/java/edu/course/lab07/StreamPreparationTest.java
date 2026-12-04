package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamPreparationTest {

    @Test
    void processesStringsWithoutChangingOriginalList() {
        List<String> words = new ArrayList<>(
                List.of("java", "", "git", "maven", "api")
        );

        List<String> originalCopy = new ArrayList<>(words);

        List<String> result = StreamPreparation.process(words);

        assertEquals(
                List.of("API", "GIT", "JAVA", "MAVEN"),
                result
        );

        assertEquals(originalCopy, words);
    }
}