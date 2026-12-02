package edu.course.lab06;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

// Аналитика по списку задач обычными циклами.
// Исходный список нигде не изменяется.
public class TaskAnalytics {

    // Сколько задач в каждом статусе.
    // EnumMap: ключи — значения enum, порядок ключей как в TaskStatus.
    // Статусы, которых нет в списке, в map не попадают.
    public Map<TaskStatus, Integer> countByStatus(List<ProjectTask> tasks) {
        checkNotNull(tasks);
        Map<TaskStatus, Integer> counts = new EnumMap<>(TaskStatus.class);
        for (ProjectTask task : tasks) {
            TaskStatus status = task.getStatus();
            if (counts.containsKey(status)) {
                counts.put(status, counts.get(status) + 1);
            } else {
                counts.put(status, 1);
            }
        }
        return counts;
    }

    // Уникальные категории.
    // TreeSet: убирает повторы и хранит категории по алфавиту.
    public Set<String> uniqueCategories(List<ProjectTask> tasks) {
        checkNotNull(tasks);
        Set<String> categories = new TreeSet<>();
        for (ProjectTask task : tasks) {
            categories.add(task.getCategory());
        }
        return categories;
    }

    // Новый список, отсортированный по часам, а при равных часах по id.
    public List<ProjectTask> sortedByEffortAndId(List<ProjectTask> tasks) {
        checkNotNull(tasks);
        List<ProjectTask> copy = new ArrayList<>(tasks); // сортируем копию, а не исходный список
        copy.sort(new EffortThenIdComparator());
        return copy;
    }

    private void checkNotNull(List<ProjectTask> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("Список задач не может быть null");
        }
    }
}
