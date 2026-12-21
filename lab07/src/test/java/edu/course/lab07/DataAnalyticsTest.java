package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private final ProjectTask api = new ProjectTask("T-1", "API", "backend", 8, TaskStatus.DONE);
    private final ProjectTask form = new ProjectTask("T-2", "Форма", " Frontend ", 5, TaskStatus.TODO);
    private final ProjectTask deploy = new ProjectTask("T-3", "Деплой", "devops", 5, TaskStatus.TODO);
    private final ProjectTask db = new ProjectTask("T-4", "БД", "Backend", 2, TaskStatus.IN_PROGRESS);

    private List<ProjectTask> sampleTasks() {
        return new ArrayList<>(List.of(api, form, deploy, db));
    }

    // --- пустой список ---

    @Test
    void emptyListGivesEmptyResults() {
        List<ProjectTask> empty = new ArrayList<>();
        assertTrue(analytics.filterByStatus(empty, TaskStatus.TODO).isEmpty());
        assertTrue(analytics.sortedCategories(empty).isEmpty());
        assertTrue(analytics.countByCategory(empty).isEmpty());
        assertTrue(analytics.sortedByHoursDescThenTitle(empty).isEmpty());
    }

    @Test
    void noMaxForEmptyList() {
        Optional<ProjectTask> result = analytics.mostExpensive(new ArrayList<>());
        assertFalse(result.isPresent());
    }

    // --- один элемент ---

    @Test
    void singleElement() {
        List<ProjectTask> one = List.of(api);
        assertEquals(List.of(api), analytics.filterByStatus(one, TaskStatus.DONE));
        assertEquals(List.of("backend"), analytics.sortedCategories(one));
        assertEquals(Map.of("backend", 1L), analytics.countByCategory(one));
        assertEquals(Optional.of(api), analytics.mostExpensive(one));
    }

    // --- несколько статусов и групп ---

    @Test
    void filterKeepsOnlyRequestedStatusInOriginalOrder() {
        assertEquals(List.of(form, deploy), analytics.filterByStatus(sampleTasks(), TaskStatus.TODO));
        assertTrue(analytics.filterByStatus(sampleTasks(), TaskStatus.READY).isEmpty());
    }

    @Test
    void categoriesAreNormalizedUniqueAndSorted() {
        // " Frontend " -> "frontend", "Backend" -> "backend"
        assertEquals(List.of("backend", "devops", "frontend"), analytics.sortedCategories(sampleTasks()));
    }

    @Test
    void countsByCategory() {
        Map<String, Long> counts = analytics.countByCategory(sampleTasks());
        assertEquals(3, counts.size());
        assertEquals(2L, counts.get("backend"));
        assertEquals(1L, counts.get("frontend"));
        assertEquals(1L, counts.get("devops"));
    }

    @Test
    void findsMostExpensiveTask() {
        Optional<ProjectTask> result = analytics.mostExpensive(sampleTasks());
        assertTrue(result.isPresent());
        assertEquals("T-1", result.get().getId()); // get() только после проверки
    }

    // --- равные основные ключи сортировки ---

    @Test
    void sortsByHoursDescThenByTitle() {
        List<ProjectTask> sorted = analytics.sortedByHoursDescThenTitle(sampleTasks());
        // 8: API; 5: "Деплой" и "Форма" по алфавиту; 2: БД
        assertEquals(List.of(api, deploy, form, db), sorted);
    }

    // --- вход не меняется ---

    @Test
    void inputListIsNotChanged() {
        List<ProjectTask> tasks = sampleTasks();
        List<ProjectTask> copy = new ArrayList<>(tasks);

        analytics.filterByStatus(tasks, TaskStatus.TODO);
        analytics.sortedCategories(tasks);
        analytics.countByCategory(tasks);
        analytics.mostExpensive(tasks);
        analytics.sortedByHoursDescThenTitle(tasks);

        assertEquals(copy, tasks);
    }
}
