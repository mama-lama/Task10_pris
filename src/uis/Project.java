package uis;

import java.time.LocalDate;
import java.util.*;

public class Project {
    public final String name;
    public final LocalDate start;
    public final LocalDate end;
    private final List<Participation> members; // uml: 1 *-- 1..*
    private ProjectStatus status; // uml: 0..* -- 1

    Project(String name, LocalDate start, LocalDate end, ResearchAssociate first, int hours) {
        this.name = Employee.required(name);
        if (start == null || end == null || end.isBefore(start))
            throw new IllegalArgumentException("Проверьте даты начала и окончания проекта.");
        this.start = start;
        this.end = end;
        status = ProjectStatus.PLANNED;
        members = new ArrayList<>();
        add(first, hours);
    }

    public ProjectStatus status() {
        return status;
    }

    public void startWork() {
        if (status != ProjectStatus.PLANNED)
            throw new IllegalArgumentException("Запустить можно только запланированный проект.");
        status = ProjectStatus.ACTIVE;
    }

    public void finish() {
        if (status != ProjectStatus.ACTIVE)
            throw new IllegalArgumentException("Завершить можно только активный проект.");
        status = ProjectStatus.COMPLETED;
    }

    public int hoursOf(int ssNo) {
        for (Participation p : members)
            if (p.member.ssNo == ssNo) return p.hours;
        return 0;
    }

    public boolean hasMember(int ssNo) {
        return members.stream().anyMatch(p -> p.member.ssNo == ssNo);
    }

    void add(ResearchAssociate member, int hours) {
        if (status == ProjectStatus.COMPLETED)
            throw new IllegalArgumentException("Проект завершён. Добавить участника нельзя.");
        if (hasMember(member.ssNo))
            throw new IllegalArgumentException("Сотрудник уже участвует в проекте.");
        Participation participation = new Participation(member, hours);
        members.add(participation);
    }

    public List<Participation> members() {
        return List.copyOf(members);
    }
}
