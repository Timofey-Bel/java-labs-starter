package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void stringBox() {
        Box<String> box = new Box<>("java");
        assertEquals("java", box.get());

        box.set("maven");
        String value = box.get(); // приведение (String) не нужно
        assertEquals("maven", value);
    }

    @Test
    void integerBox() {
        Box<Integer> box = new Box<>(10);
        assertEquals(10, box.get());

        box.set(20);
        int value = box.get();
        assertEquals(20, value);
    }

    // Эта строка не скомпилируется, потому что в Box<String> нельзя положить число:
    // Box<String> wrong = new Box<>("text"); wrong.set(42);
}
