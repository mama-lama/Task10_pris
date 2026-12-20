package uis;

import java.time.LocalDate;
import java.util.*;

public class Faculty {
    public final String name;
    private Employee dean; // uml: 0..1 -- 1
    private final List<Institute> institutes; // uml: 1 *-- 1..*

    Faculty(String name, Employee dean, Institute first) {
        this.name = Employee.required(name);
        appoint(dean);
        institutes = new ArrayList<>();
        add(first);
    }

    public Employee dean() {
        return dean;
    }

    void appoint(Employee person) {
        this.dean = Objects.requireNonNull(person);
    }

    void add(Institute unit) {
        institutes.add(Objects.requireNonNull(unit));
    }

    public List<Institute> institutes() {
        return List.copyOf(institutes);
    }
}
