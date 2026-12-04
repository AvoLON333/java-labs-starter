package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class DataAnalytics {

    public List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<String> getSortedCategories(List<Task> tasks) {
        return tasks.stream()
                .map(task -> normalizeCategory(task.getCategory()))
                .sorted()
                .collect(Collectors.toList());
    }

    public Map<String, Long> countByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> normalizeCategory(task.getCategory()),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    public Optional<Task> findMaxEffort(List<Task> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(Task::getEffort));
    }

    public List<Task> sortTasks(List<Task> tasks) {
        return tasks.stream()
                .sorted(
                        Comparator.comparingInt(Task::getEffort)
                                .reversed()
                                .thenComparing(Task::getTitle)
                )
                .collect(Collectors.toList());
    }

    private String normalizeCategory(String category) {
        return category.trim().toUpperCase(Locale.ROOT);
    }
}
