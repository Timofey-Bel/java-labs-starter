package edu.course.lab06;

import java.util.Comparator;

// Сравнивает задачи сначала по трудоемкости (по возрастанию),
// а при равных часах — по id (по алфавиту).
public class EffortThenIdComparator implements Comparator<ProjectTask> {

    @Override
    public int compare(ProjectTask first, ProjectTask second) {
        // Integer.compare вместо first - second: вычитание может переполниться
        int byHours = Integer.compare(first.getEstimatedHours(), second.getEstimatedHours());
        if (byHours != 0) {
            return byHours;
        }
        return first.getId().compareTo(second.getId());
    }
}
