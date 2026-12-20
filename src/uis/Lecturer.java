package uis;

import java.time.LocalDate;
import java.util.*;

public class Lecturer extends ResearchAssociate {
    private final List<Course> courses; // uml: 1..* -- 1..*

    public Lecturer(int ssNo, String name, String email, String field, Institute unit, Course first) {
        super(ssNo, name, email, field, unit);
        courses = new ArrayList<>();
        teach(first);
    }

    public String role() {
        return "Преподаватель";
    }

    final void teach(Course course) {
        if (course == null) throw new IllegalArgumentException("Нужен учебный курс.");
        if (courses.stream().anyMatch(c -> c.id == course.id))
            throw new IllegalArgumentException("Этот преподаватель уже ведёт курс.");
        courses.add(course);
    }

    public List<Course> courses() {
        return List.copyOf(courses);
    }

    public void appendCourses(Report report) {
        report.addLine("Учебные курсы");
        double total = 0;
        for (Course course : courses()) {
            report.addLine("  " + course.name + " · " + course.weeklyHours + " ч/нед.");
            total += course.weeklyHours;
        }
        report.addLine("Итого по курсам: " + total + " ч/нед.");
    }
}
