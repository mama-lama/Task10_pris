package uis;

import java.time.LocalDate;
import java.util.*;

public class ResearchAssociate extends Employee {
    public final String fieldOfStudy;
    private final List<Institute> institutes; // uml: 1..* --o 1..*

    public ResearchAssociate(int ssNo, String name, String email, String field, Institute first) {
        super(ssNo, name, email);
        fieldOfStudy = required(field);
        institutes = new ArrayList<>();
        attach(first);
    }

    public String role() {
        return "Научный сотрудник";
    }

    final void attach(Institute unit) {
        if (unit == null) throw new IllegalArgumentException("Нужна кафедра.");
        if (institutes.contains(unit)) throw new IllegalArgumentException("Сотрудник уже на этой кафедре.");
        institutes.add(unit);
    }

    public List<Institute> institutes() {
        return List.copyOf(institutes);
    }
}
