package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class StreamPreparation {

    public static List<String> process(List<String> words) {
        return words.stream()
                .filter(word -> !word.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .collect(Collectors.toList());
    }
}
