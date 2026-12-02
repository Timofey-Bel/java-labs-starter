package edu.course.lab06;

import java.util.ArrayList;
import java.util.NoSuchElementException;

// Стек: последний положенный элемент достается первым.
// Вершина стека — последний элемент списка, поэтому push и pop работают за O(1).
public final class Stack<T> {

    private final ArrayList<T> items = new ArrayList<>();

    public void push(T value) {
        if (value == null) {
            throw new IllegalArgumentException("null нельзя положить в стек");
        }
        items.add(value);
    }

    public T pop() {
        if (isEmpty()) {
            throw new NoSuchElementException("Стек пуст");
        }
        return items.remove(items.size() - 1);
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Стек пуст");
        }
        return items.get(items.size() - 1);
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
