package edu.course.lab06;

// Коробка для одного значения типа T.
// T подставляется при создании: Box<String>, Box<Integer> и т.д.
public class Box<T> {

    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }
}
