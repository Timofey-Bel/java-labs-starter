package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

// Аналитика задач через Stream API.
// Ни один метод не меняет входной список и ничего не печатает.
public class DataAnalytics {

    // 1. Задачи с нужным статусом (порядок как во входном списке).
    public List<ProjectTask> filterByStatus(List<ProjectTask> tasks, TaskStatus status) {
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    // 2. Категории без повторов: обрезаем пробелы, переводим в нижний регистр, сортируем.
    public List<String> sortedCategories(List<ProjectTask> tasks) {
        return tasks.stream()
                .map(task -> normalize(task.getCategory()))
                .distinct()
                .sorted()
                .toList();
    }

    // 3. Сколько задач в каждой категории (категории тоже нормализуются).
    public Map<String, Long> countByCategory(List<ProjectTask> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> normalize(task.getCategory()),
                        Collectors.counting()));
    }

    // 4. Самая трудоемкая задача. Для пустого списка — Optional.empty().
    public Optional<ProjectTask> mostExpensive(List<ProjectTask> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(ProjectTask::getEstimatedHours));
    }

    // 5. Новый список: сначала по часам (больше часов — раньше), при равенстве по названию.
    public List<ProjectTask> sortedByHoursDescThenTitle(List<ProjectTask> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparingInt(ProjectTask::getEstimatedHours).reversed()
                        .thenComparing(ProjectTask::getTitle))
                .toList();
    }

    private String normalize(String text) {
        return text.trim().toLowerCase();
    }
}
