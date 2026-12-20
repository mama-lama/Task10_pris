package uis;

import java.time.LocalDate;
import java.util.*;

public class University {
    private final List<Faculty> faculties; // uml: 1 *-- 1..*
    private final List<Employee> employees; // uml: 1 o-- 1..*
    private final List<Project> projects; // uml: 1 -- 0..*

    private University() {
        faculties = new ArrayList<>();
        employees = new ArrayList<>();
        projects = new ArrayList<>();
    }

    public static University example() {
        University u = new University();
        Institute systems = new Institute("ИС", "ул. Научная, 1");
        Institute algebra = new Institute("Алгебра", "ул. Научная, 2");
        Course uml = new Course(101, "Проектирование ИС", 4);
        Employee anna = new AdministrativeEmployee(1001, "Анна Орлова", "orla@example.org");
        Lecturer ivan = new Lecturer(1002, "Иван Белов", "ivan@example.org", "Моделирование", systems, uml);
        ResearchAssociate elena = new ResearchAssociate(1003, "Елена Соколова", "elena@example.org", "Графы", algebra);
        Lecturer pavel = new Lecturer(1004, "Павел Котов", "pavel@example.org", "Базы данных", systems, uml);
        u.employees.addAll(List.of(anna, ivan, elena, pavel));
        u.faculties.add(new Faculty("ФКН", anna, systems));
        u.faculties.add(new Faculty("Математический", elena, algebra));
        u.openProject("Атлас", LocalDate.of(2026, 2, 1), LocalDate.of(2027, 1, 31), 1002, 40);
        return u;
    }

    public int employeeCount() {
        return employees.size();
    }

    public Employee employee(int ssNo) {
        return employees.stream().filter(e -> e.ssNo == ssNo).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Сотрудник не найден."));
    }

    public ResearchAssociate researcher(int ssNo) {
        if (employee(ssNo) instanceof ResearchAssociate person) return person;
        throw new IllegalArgumentException("Нужен научный сотрудник или преподаватель.");
    }

    public Lecturer lecturer(int ssNo) {
        if (employee(ssNo) instanceof Lecturer person) return person;
        throw new IllegalArgumentException("Курс может вести только преподаватель.");
    }

    public Faculty faculty(String name) {
        return faculties.stream().filter(f -> f.name.equalsIgnoreCase(name)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Факультет не найден."));
    }

    public Institute institute(String name) {
        return faculties.stream().flatMap(f -> f.institutes().stream())
            .filter(i -> i.name.equalsIgnoreCase(name)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Кафедра не найдена."));
    }

    public Project project(String name) {
        return projects.stream().filter(p -> p.name.equalsIgnoreCase(name)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Проект не найден."));
    }

    public Course course(int id) {
        return courses().stream().filter(c -> c.id == id).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Курс не найден."));
    }

    public void register(Employee person) {
        if (person == null) throw new IllegalArgumentException("Нужен сотрудник.");
        if (employees.stream().anyMatch(e -> e.ssNo == person.ssNo))
            throw new IllegalArgumentException("Этот социальный код уже занят.");
        if (person instanceof ResearchAssociate r) {
            for (Institute i : r.institutes())
                if (institute(i.name) != i) throw new IllegalArgumentException("Чужая кафедра.");
        }
        if (person instanceof Lecturer l) {
            for (Course c : l.courses())
                if (course(c.id) != c) throw new IllegalArgumentException("Чужой курс.");
        }
        employees.add(person);
    }

    public void appoint(String faculty, int ssNo) {
        Faculty f = faculty(faculty);
        Employee person = employee(ssNo);
        checkDean(person);
        f.appoint(person);
    }

    public void attach(int ssNo, String institute) {
        researcher(ssNo).attach(institute(institute));
    }

    public void openProject(String name, LocalDate start, LocalDate end, int ssNo, int hours) {
        String key = Employee.required(name);
        if (projects.stream().anyMatch(p -> p.name.equalsIgnoreCase(key)))
            throw new IllegalArgumentException("Проект с таким названием уже есть.");
        projects.add(new Project(key, start, end, researcher(ssNo), hours));
    }

    public void assign(String name, int ssNo, int hours) {
        Project target = project(name);
        ResearchAssociate member = researcher(ssNo);
        target.add(member, hours);
    }

    public void openCourse(int id, String name, double weeklyHours, int ssNo) {
        if (courses().stream().anyMatch(c -> c.id == id))
            throw new IllegalArgumentException("Этот ID курса уже занят.");
        lecturer(ssNo).teach(new Course(id, name, weeklyHours));
    }

    public void teach(int id, int ssNo) {
        lecturer(ssNo).teach(course(id));
    }

    public void openFaculty(String name, int dean, String unit, String address, int researcher) {
        String key = Employee.required(name);
        if (faculties.stream().anyMatch(f -> f.name.equalsIgnoreCase(key)))
            throw new IllegalArgumentException("Факультет с таким названием уже есть.");
        Employee person = employee(dean);
        checkDean(person);
        ResearchAssociate first = researcher(researcher);
        Institute department = newInstitute(unit, address);
        Faculty faculty = new Faculty(key, person, department);
        first.attach(department);
        faculties.add(faculty);
    }

    public void openInstitute(String faculty, String name, String address, int researcher) {
        Faculty target = faculty(faculty);
        ResearchAssociate first = researcher(researcher);
        Institute department = newInstitute(name, address);
        first.attach(department);
        target.add(department);
    }

    private void checkDean(Employee person) {
        if (faculties.stream().anyMatch(f -> f.dean() == person))
            throw new IllegalArgumentException("Сотрудник уже возглавляет факультет.");
    }

    private Institute newInstitute(String name, String address) {
        Institute unit = new Institute(name, address);
        if (faculties.stream().flatMap(f -> f.institutes().stream())
                .anyMatch(i -> i.name.equalsIgnoreCase(unit.name)))
            throw new IllegalArgumentException("Кафедра с таким названием уже есть.");
        return unit;
    }

    private List<Course> courses() {
        return employees.stream().filter(Lecturer.class::isInstance)
            .flatMap(e -> ((Lecturer) e).courses().stream()).distinct().toList();
    }

    public Report projectReport(int ssNo) {
        ResearchAssociate person = researcher(ssNo);
        Report report = new Report("Научные проекты · " + person.name);
        long total = 0;
        for (Project p : projects) {
            int hours = p.hoursOf(ssNo);
            if (hours > 0) {
                report.addLine("  " + p.name + " · " + p.status() + " · " + hours + " ч");
                total += hours;
            }
        }
        if (total == 0) report.addLine("  Участия в проектах пока нет.");
        report.addLine("Итого по проектам за весь срок: " + total + " ч");
        return report;
    }

    public Report workload(int ssNo) {
        Lecturer person = lecturer(ssNo);
        Report report = projectReport(ssNo);
        person.appendCourses(report);
        return report;
    }

    public String summary() {
        StringBuilder out = new StringBuilder("ФАКУЛЬТЕТЫ И КАФЕДРЫ\n");
        for (Faculty f : faculties) {
            out.append(f.name).append("  |  декан ").append(f.dean().name).append("\n");
            for (Institute unit : f.institutes())
                out.append("  ").append(unit.name).append("  ·  ").append(unit.address).append("\n");
        }
        out.append("\nСОТРУДНИКИ  ·  Всего: ").append(employeeCount()).append("\n");
        for (Employee e : employees) {
            out.append(e.ssNo).append("  ").append(e.name).append("  |  ").append(e.role())
                .append("  |  ").append(e.email).append("\n");
            if (e instanceof ResearchAssociate r)
                out.append("      ").append(r.fieldOfStudy).append("  ·  Кафедры: ")
                    .append(String.join(", ", r.institutes().stream().map(i -> i.name).toList())).append("\n");
        }
        out.append("\nПРОЕКТЫ\n");
        for (Project p : projects) {
            out.append(p.name).append(" · ").append(p.status()).append("  |  ").append(p.start).append(" — ").append(p.end).append("\n");
            for (Participation x : p.members())
                out.append("  ").append(x.member.ssNo).append("  ").append(x.member.name)
                    .append("  ·  ").append(x.hours).append(" ч\n");
        }
        out.append("\nКУРСЫ\n");
        for (Course c : courses()) {
            out.append(c.id).append("  ").append(c.name).append("  ·  ").append(c.weeklyHours).append(" ч/нед.\n");
            for (Employee e : employees)
                if (e instanceof Lecturer l && l.courses().contains(c))
                    out.append("  ").append(e.ssNo).append("  ").append(e.name).append("\n");
        }
        return out.toString();
    }
}
