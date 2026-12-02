package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushIncreasesSize() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");
        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
    }

    @Test
    void peekReturnsTopWithoutRemoving() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");
        assertEquals("b", stack.peek());
        assertEquals(2, stack.size());
    }

    @Test
    void popReturnsInReverseOrder() {
        Stack<Integer> stack = new Stack<>();
        stack.push(1);
        stack.push(2);
        stack.push(3);
        assertEquals(3, stack.pop());
        assertEquals(2, stack.pop());
        assertEquals(1, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void worksWithProjectTask() {
        Stack<ProjectTask> stack = new Stack<>();
        ProjectTask task = new ProjectTask("T-1", "Задача", "backend", 2, TaskStatus.TODO);
        stack.push(task);
        ProjectTask top = stack.pop(); // без приведения типа
        assertEquals("T-1", top.getId());
    }

    @Test
    void popAndPeekOnEmptyThrow() {
        Stack<String> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertThrows(NoSuchElementException.class, () -> stack.peek());
    }

    @Test
    void pushNullThrows() {
        Stack<String> stack = new Stack<>();
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        assertTrue(stack.isEmpty());
    }
}
