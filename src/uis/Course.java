package uis;

import java.time.LocalDate;
import java.util.*;

public class Course {
    public final int id;
    public final String name;
    public final double weeklyHours;

    Course(int id, String name, double weeklyHours) {
        if (id <= 0) throw new IllegalArgumentException("ID курса должен быть положительным.");
        if (!Double.isFinite(weeklyHours) || weeklyHours <= 0)
            throw new IllegalArgumentException("Нагрузка должна быть больше нуля.");
        this.id = id;
        this.name = Employee.required(name);
        this.weeklyHours = weeklyHours;
    }
}
