package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void filtersTasksByStatus() {
        List<Task> tasks = List.of(
                new Task(TaskStatus.NEW, "Backend", "Create API", 5),
                new Task(TaskStatus.DONE, "Testing", "Write tests", 8),
                new Task(TaskStatus.DONE, "Backend", "Fix login", 3)
        );

        List<Task> result = analytics.filterByStatus(tasks, TaskStatus.DONE);

        assertEquals(2, result.size());
        assertTrue(result.stream()
                .allMatch(task -> task.getStatus() == TaskStatus.DONE));
    }

    @Test
    void returnsEmptyListWhenNoTasksMatchStatus() {
        List<Task> tasks = List.of(
                new Task(TaskStatus.NEW, "Backend", "Create API", 5)
        );

        List<Task> result = analytics.filterByStatus(tasks, TaskStatus.DONE);

        assertTrue(result.isEmpty());
    }

    @Test
    void returnsSortedNormalizedCategories() {
        List<Task> tasks = List.of(
                new Task(TaskStatus.NEW, " backend ", "Create API", 5),
                new Task(TaskStatus.DONE, "testing", "Write tests", 8),
                new Task(TaskStatus.NEW, "Frontend", "Create page", 3)
        );

        List<String> result = analytics.getSortedCategories(tasks);

        assertEquals(
                List.of("BACKEND", "FRONTEND", "TESTING"),
                result
        );
    }

    @Test
    void countsTasksByCategory() {
        List<Task> tasks = List.of(
                new Task(TaskStatus.NEW, "Backend", "Create API", 5),
                new Task(TaskStatus.DONE, "backend", "Fix login", 3),
                new Task(TaskStatus.NEW, "Testing", "Write tests", 8),
                new Task(TaskStatus.DONE, "Testing", "Check API", 4)
        );

        Map<String, Long> result = analytics.countByCategory(tasks);

        assertEquals(2L, result.get("BACKEND"));
        assertEquals(2L, result.get("TESTING"));
        assertEquals(2, result.size());
    }

    @Test
    void findsTaskWithMaximumEffort() {
        List<Task> tasks = List.of(
                new Task(TaskStatus.NEW, "Backend", "Create API", 5),
                new Task(TaskStatus.DONE, "Testing", "Write tests", 8),
                new Task(TaskStatus.NEW, "Frontend", "Create page", 3)
        );

        Optional<Task> result = analytics.findMaxEffort(tasks);

        assertTrue(result.isPresent());
        assertEquals("Write tests", result.orElseThrow().getTitle());
    }

    @Test
    void returnsEmptyOptionalWhenListIsEmpty() {
        List<Task> tasks = List.of();

        Optional<Task> result = analytics.findMaxEffort(tasks);

        assertTrue(result.isEmpty());
    }

    @Test
    void sortsTasksByEffortAndThenByTitle() {
        List<Task> tasks = List.of(
                new Task(TaskStatus.NEW, "Backend", "Fix login", 5),
                new Task(TaskStatus.DONE, "Testing", "Write tests", 8),
                new Task(TaskStatus.NEW, "Frontend", "Create API", 5),
                new Task(TaskStatus.NEW, "Backend", "Update README", 2)
        );

        List<Task> result = analytics.sortTasks(tasks);

        assertEquals(
                List.of("Write tests", "Create API", "Fix login", "Update README"),
                result.stream()
                        .map(Task::getTitle)
                        .collect(java.util.stream.Collectors.toList())
        );
    }

    @Test
    void analyticsDoNotChangeOriginalList() {
        List<Task> tasks = new ArrayList<>(List.of(
                new Task(TaskStatus.NEW, "Backend", "Create API", 5),
                new Task(TaskStatus.DONE, "Testing", "Write tests", 8)
        ));

        List<Task> originalCopy = new ArrayList<>(tasks);

        analytics.sortTasks(tasks);
        analytics.filterByStatus(tasks, TaskStatus.DONE);
        analytics.getSortedCategories(tasks);
        analytics.countByCategory(tasks);
        analytics.findMaxEffort(tasks);

        assertEquals(originalCopy, tasks);
    }

    @Test
    void worksWithOneTask() {
        Task task = new Task(TaskStatus.NEW, "Backend", "Create API", 5);

        List<Task> tasks = List.of(task);

        assertEquals(1, analytics.filterByStatus(tasks, TaskStatus.NEW).size());
        assertEquals(task, analytics.findMaxEffort(tasks).orElseThrow());
        assertEquals(1, analytics.sortTasks(tasks).size());
    }

    @Test
    void worksWithEmptyList() {
        List<Task> tasks = List.of();

        assertTrue(analytics.filterByStatus(tasks, TaskStatus.NEW).isEmpty());
        assertTrue(analytics.getSortedCategories(tasks).isEmpty());
        assertTrue(analytics.countByCategory(tasks).isEmpty());
        assertTrue(analytics.findMaxEffort(tasks).isEmpty());
        assertTrue(analytics.sortTasks(tasks).isEmpty());
    }
}