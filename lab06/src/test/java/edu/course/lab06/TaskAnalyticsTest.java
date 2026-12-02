package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskAnalyticsTest {

    private final TaskAnalytics analytics = new TaskAnalytics();

    private List<ProjectTask> sampleTasks() {
        List<ProjectTask> tasks = new ArrayList<>();
        tasks.add(new ProjectTask("T-3", "Деплой", "devops", 5, TaskStatus.TODO));
        tasks.add(new ProjectTask("T-1", "API", "backend", 8, TaskStatus.DONE));
        tasks.add(new ProjectTask("T-2", "Форма", "frontend", 5, TaskStatus.TODO));
        tasks.add(new ProjectTask("T-4", "БД", "backend", 2, TaskStatus.IN_PROGRESS));
        return tasks;
    }

    @Test
    void countsTasksByStatus() {
        Map<TaskStatus, Integer> counts = analytics.countByStatus(sampleTasks());

        assertEquals(2, counts.get(TaskStatus.TODO));
        assertEquals(1, counts.get(TaskStatus.DONE));
        assertEquals(1, counts.get(TaskStatus.IN_PROGRESS));
        assertFalse(counts.containsKey(TaskStatus.READY));
    }

    @Test
    void uniqueCategoriesWithoutRepeatsInAlphabeticalOrder() {
        Set<String> categories = analytics.uniqueCategories(sampleTasks());

        assertEquals(3, categories.size());
        assertEquals(List.of("backend", "devops", "frontend"), new ArrayList<>(categories));
    }

    @Test
    void sortsByHoursThenById() {
        List<ProjectTask> sorted = analytics.sortedByEffortAndId(sampleTasks());

        // 2 часа: T-4; 5 часов: T-2 и T-3 (по id); 8 часов: T-1
        assertEquals("T-4", sorted.get(0).getId());
        assertEquals("T-2", sorted.get(1).getId());
        assertEquals("T-3", sorted.get(2).getId());
        assertEquals("T-1", sorted.get(3).getId());
    }

    @Test
    void sortingDoesNotChangeOriginalList() {
        List<ProjectTask> original = sampleTasks();
        List<ProjectTask> copy = new ArrayList<>(original);

        analytics.sortedByEffortAndId(original);

        assertEquals(copy, original);
    }

    @Test
    void emptyListGivesEmptyResults() {
        List<ProjectTask> empty = new ArrayList<>();
        assertTrue(analytics.countByStatus(empty).isEmpty());
        assertTrue(analytics.uniqueCategories(empty).isEmpty());
        assertTrue(analytics.sortedByEffortAndId(empty).isEmpty());
    }

    @Test
    void nullListThrows() {
        assertThrows(IllegalArgumentException.class, () -> analytics.countByStatus(null));
    }
}
