package uis;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.CancellationException;

public class Main {
    private final University university; // uml: 1 -- 1
    private final Scanner input;

    public Main(University university, Scanner input) {
        this.university = university;
        this.input = input;
    }

    public static void main(String[] args) {
        University university = University.example();
        Main ui = new Main(university, new Scanner(System.in, StandardCharsets.UTF_8));
        if (args.length > 0 && args[0].equals("--demo")) ui.demo();
        else ui.run();
    }

    public void run() {
        System.out.println("УНИВЕРСИТЕТСКАЯ ИНФОРМАЦИОННАЯ СИСТЕМА");
        System.out.println("Учебные данные. Изменения действуют до выхода. Для отмены введите /.");
        menu();
        while (true) {
            try {
                int choice = number("Действие (99 — меню, 0 — выход)");
                if (choice == 0) return;
                command(choice);
            } catch (NumberFormatException ex) {
                System.out.println("Ошибка: проверьте формат числа.");
            } catch (DateTimeParseException ex) {
                System.out.println("Ошибка: нужна существующая дата в формате ГГГГ-ММ-ДД.");
            } catch (IllegalArgumentException ex) {
                System.out.println("Ошибка: " + ex.getMessage());
            } catch (CancellationException ex) {
                System.out.println("Ввод отменён.");
            } catch (NoSuchElementException ex) {
                return;
            }
        }
    }

    private void menu() {
        System.out.println("""
                1   Посмотреть сводку университета
                2   Зарегистрировать сотрудника
                3   Назначить декана
                4   Прикрепить сотрудника к кафедре
                5   Создать проект
                6   Добавить сотрудника в проект
                7   Открыть учебный курс
                8   Назначить преподавателя на курс
                9   Создать факультет
                10  Создать кафедру
                11  Изменить статус проекта
                12  Получить отчёт по своим проектам
                13  Получить сводный отчёт о нагрузке
                99  Показать меню
                0   Выйти
                """);
    }

    private void command(int choice) {
        switch (choice) {
            case 1 -> { System.out.println(university.summary()); return; }
            case 2 -> register();
            case 3 -> university.appoint(ask("Факультет"), number("Код нового декана"));
            case 4 -> university.attach(number("Код научного сотрудника"), ask("Кафедра"));
            case 5 -> university.openProject(ask("Новый проект"), date("Начало"),
                    date("Окончание"), number("Код первого участника"), number("Часы"));
            case 6 -> {
                String name = ask("Проект");
                int ssNo = number("Код сотрудника");
                int hours = number("Часы");
                university.assign(name, ssNo, hours);
                System.out.printf("Участие сохранено: %s · %d · %d ч%n", name, ssNo, hours);
                return;
            }
            case 7 -> university.openCourse(number("ID нового курса"), ask("Название"),
                    Double.parseDouble(ask("Часов в неделю").replace(',', '.')), number("Код преподавателя"));
            case 8 -> university.teach(number("ID курса"), number("Код преподавателя"));
            case 9 -> university.openFaculty(ask("Новый факультет"), number("Код декана"),
                    ask("Новая кафедра"), ask("Адрес"), number("Код научного сотрудника"));
            case 10 -> university.openInstitute(ask("Факультет"), ask("Новая кафедра"),
                    ask("Адрес"), number("Код научного сотрудника"));
            case 11 -> {
                Project project = university.project(ask("Проект"));
                int action = number("1 — запустить, 2 — завершить");
                if (action == 1) project.startWork();
                else if (action == 2) project.finish();
                else throw new IllegalArgumentException("Выберите 1 или 2.");
                System.out.println("Статус проекта: " + project.status());
                return;
            }
            case 12 -> { show(university.projectReport(number("Свой код сотрудника"))); return; }
            case 13 -> { show(university.workload(number("Свой код преподавателя"))); return; }
            case 99 -> { menu(); return; }
            default -> throw new IllegalArgumentException("Нет такого пункта. Введите 99 для просмотра меню.");
        }
        System.out.println("Изменения сохранены в текущем сеансе.");
    }

    private void register() {
        int kind = number("1 — административный, 2 — научный, 3 — преподаватель");
        if (kind < 1 || kind > 3) throw new IllegalArgumentException("Выберите тип от 1 до 3.");
        int code = number("Социальный код");
        String name = ask("Имя и фамилия");
        String email = ask("Электронная почта");
        if (kind == 1) {
            university.register(new AdministrativeEmployee(code, name, email));
        } else {
            String field = ask("Область исследований");
            Institute unit = university.institute(ask("Кафедра"));
            if (kind == 2) university.register(new ResearchAssociate(code, name, email, field, unit));
            else university.register(new Lecturer(code, name, email, field, unit,
                    university.course(number("ID существующего курса"))));
        }
    }

    private String ask(String label) {
        System.out.print(label + ": ");
        System.out.flush();
        String value = input.nextLine().strip();
        if (value.equals("/")) throw new CancellationException();
        return Employee.required(value);
    }

    private int number(String label) {
        return Integer.parseInt(ask(label));
    }

    private LocalDate date(String label) {
        return LocalDate.parse(ask(label + " (ГГГГ-ММ-ДД)"));
    }

    private void show(Report report) {
        System.out.println(report.text());
        while (true) {
            String save = ask("Сохранить отчёт в файл? 1 — да, 0 — нет");
            if (save.equals("0")) return;
            if (save.equals("1")) {
                System.out.println("Файл: " + report.save());
                return;
            }
            System.out.println("Выберите 1 или 0.");
        }
    }

    private void demo() {
        System.out.println("УНИВЕРСИТЕТСКАЯ ИНФОРМАЦИОННАЯ СИСТЕМА");
        System.out.println("Сотрудников: " + university.employeeCount()
                + " · Декан ФКН: " + university.faculty("ФКН").dean().name);
        Project atlas = university.project("Атлас");
        System.out.println("Проект «Атлас» · " + atlas.status());
        atlas.startWork();
        System.out.println("Запуск проекта · " + atlas.status());
        university.assign("Атлас", 1003, 12);
        System.out.println("Добавлена Елена Соколова · 12 ч. Участников: " + atlas.members().size());
        try {
            university.assign("Атлас", 1003, 8);
        } catch (IllegalArgumentException ex) {
            System.out.println("Повторное назначение: " + ex.getMessage());
        }
        System.out.println();
        System.out.println(university.projectReport(1003).text());
        university.openCourse(202, "Базы данных", 2.5, 1002);
        Report report = university.workload(1002);
        System.out.println();
        System.out.println(report.text());
        System.out.println("Файл: " + report.save());
        atlas.finish();
        System.out.println();
        System.out.println("Завершение проекта · " + atlas.status());
        try {
            university.assign("Атлас", 1004, 10);
        } catch (IllegalArgumentException ex) {
            System.out.println("Новая заявка: " + ex.getMessage());
        }
    }
}
