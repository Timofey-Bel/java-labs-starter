package edu.course.lab07;

import java.util.Comparator;
import java.util.List;

// Подготовительная часть: обработка строк через Stream API.
public class StringProcessing {

    // Убирает пустые строки, переводит в верхний регистр,
    // сортирует сначала по длине, потом по алфавиту.
    public static List<String> upperCaseSorted(List<String> words) {
        return words.stream()
                .filter(word -> !word.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
