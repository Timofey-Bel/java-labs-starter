package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StringProcessingTest {

    @Test
    void filtersUppercasesAndSorts() {
        List<String> words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copy = new ArrayList<>(words); // копия до обработки

        List<String> result = StringProcessing.upperCaseSorted(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copy, words); // исходный список не изменился
    }
}
