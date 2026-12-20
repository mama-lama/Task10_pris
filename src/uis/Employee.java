package uis;

import java.time.LocalDate;
import java.util.*;

public abstract class Employee {
    public final int ssNo;
    public final String name;
    public final String email;

    protected Employee(int ssNo, String name, String email) {
        if (ssNo <= 0) throw new IllegalArgumentException("Социальный код должен быть положительным.");
        this.ssNo = ssNo;
        this.name = required(name);
        this.email = required(email);
        if (!this.email.matches("[^@\\s]+@[^@\\s.]+(?:\\.[^@\\s.]+)+"))
            throw new IllegalArgumentException("Проверьте адрес электронной почты.");
    }

    public abstract String role();

    static String required(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Поле не может быть пустым.");
        return value.strip();
    }
}
