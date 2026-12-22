package ru.vsu.uis.app;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import ru.vsu.uis.model.Course;
import ru.vsu.uis.model.Employee;
import ru.vsu.uis.model.Faculty;
import ru.vsu.uis.model.Institute;
import ru.vsu.uis.model.Lecturer;
import ru.vsu.uis.model.Project;
import ru.vsu.uis.model.ResearchStaff;
import ru.vsu.uis.model.University;
import ru.vsu.uis.service.UniversityService;

/**
 * Консольное приложение «Университетская информационная система».
 *
 * <p>Без аргументов выполняется демонстрационный сценарий, покрывающий все
 * прецеденты диаграммы. С флагом {@code --menu} открывается интерактивное меню.</p>
 */
public final class Main {

    private static final int WIDTH = 88;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private Main() {
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true,
                StandardCharsets.UTF_8));

        UniversityService service = DemoData.build();
        printHeader(service.getUniversity());

        boolean interactive = args.length > 0
                && ("--menu".equalsIgnoreCase(args[0])
                || "--interactive".equalsIgnoreCase(args[0]));
        if (interactive) {
            runInteractive(service);
        } else {
            printDemo(service);
        }
    }

    // ------------------------------------------------------------------
    // Демонстрационный сценарий
    // ------------------------------------------------------------------

    private static void printDemo(UniversityService service) {
        printCatalogue(service);
        printStaffAndDean(service);
        printAttachment(service);
        printProjects(service);
        printLifecycle(service);
        printCourses(service);
        printReports(service);
        printRegistry(service);

        System.out.println();
        System.out.println("=".repeat(WIDTH));
        System.out.println(center("Демонстрационный сценарий выполнен успешно"));
        System.out.println("=".repeat(WIDTH));
    }

    private static void printCatalogue(UniversityService service) {
        section("UC1–UC2. Справочник факультетов и кафедр");
        for (Faculty faculty : service.getFaculties()) {
            System.out.printf("Факультет «%s» (сотрудников: %d)%n",
                    faculty.getName(), faculty.getEmployeeCount());
            for (Institute institute : faculty.getInstitutes()) {
                System.out.printf("   • %s — %s (научных сотрудников: %d)%n",
                        institute.getName(), institute.getAddress(),
                        institute.getStaff().size());
            }
        }
        System.out.printf("Всего сотрудников в университете: %d%n",
                service.getUniversity().getNumberOfEmployees());
    }

    private static void printStaffAndDean(UniversityService service) {
        section("UC3–UC5. Приём сотрудников и назначение декана");
        for (Employee employee : service.getEmployees()) {
            System.out.println("   " + employee.getCard());
        }
        for (Faculty faculty : service.getFaculties()) {
            if (faculty.getDean() != null) {
                System.out.printf("Декан факультета «%s»: %s%n",
                        faculty.getName(), faculty.getDean().getName());
            }
        }
        System.out.println("Всего сотрудников: "
                + service.getUniversity().getNumberOfEmployees());
    }

    private static void printAttachment(UniversityService service) {
        section("UC6. Прикрепить научного сотрудника к кафедре");
        ResearchStaff staff = service.findResearchStaff("203-103-103");
        System.out.println("Сотрудник: " + staff.getName());
        for (Institute institute : staff.getInstitutes()) {
            System.out.println("   • " + institute.getName());
        }
    }

    private static void printProjects(UniversityService service) {
        section("UC7–UC8. Проекты и участие научных сотрудников");
        for (Project project : service.getProjects()) {
            System.out.printf("Проект «%s»: %s — %s, статус «%s»%n",
                    project.getName(), DATE_FORMAT.format(project.getStartDate()),
                    DATE_FORMAT.format(project.getEndDate()), project.getStatus());
            for (var participation : project.getParticipations()) {
                System.out.printf("   • %s — %d ч%n",
                        participation.getStaff().getName(), participation.getHours());
            }
            System.out.printf("   Итого: %d ч%n", project.getTotalHours());
        }
    }

    private static void printCourses(UniversityService service) {
        section("UC10–UC12. Учебные курсы, преподаватели и нагрузка");
        for (Course course : service.getCourses()) {
            System.out.println("   " + course);
            if (course.getLecturers().isEmpty()) {
                System.out.println("      преподаватели не назначены");
            } else {
                for (Lecturer lecturer : course.getLecturers()) {
                    System.out.println("      преподаватель: " + lecturer.getName());
                }
            }
        }
        Lecturer lecturer = (Lecturer) service.findEmployee("202-102-102");
        int load = service.getLecturerWeeklyLoad("202-102-102");
        System.out.printf("Учебная нагрузка %s: %d ч/нед%n",
                lecturer.getName(), load);
    }

    private static void printLifecycle(UniversityService service) {
        section("UC9. Управление жизненным циклом проекта");
        for (Project project : service.getProjects()) {
            System.out.printf("Проект «%s»: %s%n",
                    project.getName(), project.getStatus().getCaption());
        }
        System.out.println("Переходы: CREATED → RECRUITING → ACTIVE → SUSPENDED"
                + " → ACTIVE → FINISHED");
    }

    private static void printReports(UniversityService service) {
        section("UC13. Сформировать отчёт по кафедре");
        for (String line : service.buildInstituteReport(
                "Факультет компьютерных наук",
                "Кафедра системного программирования").split("\n")) {
            System.out.println("   " + line);
        }
        section("UC14. Получить сведения о сотруднике");
        for (String line : service.buildStaffCard("202-102-102").split("\n")) {
            System.out.println("   " + line);
        }
    }

    private static void printRegistry(UniversityService service) {
        section("UC15. Просмотреть реестры проектов и курсов");
        for (String line : service.buildRegistryReport().split("\n")) {
            System.out.println("   " + line);
        }
    }

    // ------------------------------------------------------------------
    // Интерактивный режим
    // ------------------------------------------------------------------

    private static void runInteractive(UniversityService service) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        while (true) {
            System.out.println("-".repeat(WIDTH));
            System.out.println("Меню:");
            System.out.println("  1 — факультеты и кафедры");
            System.out.println("  2 — список сотрудников");
            System.out.println("  3 — реестры проектов и курсов");
            System.out.println("  4 — отчёт по кафедре");
            System.out.println("  5 — сведения о сотруднике");
            System.out.println("  6 — учебная нагрузка преподавателя");
            System.out.println("  7 — вовлечь сотрудника в проект");
            System.out.println("  8 — прикрепить сотрудника к кафедре");
            System.out.println("  0 — выход");
            System.out.print("Выбор: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> printCatalogue(service);
                    case "2" -> printStaffAndDean(service);
                    case "3" -> printRegistry(service);
                    case "4" -> readInstituteReport(service, scanner);
                    case "5" -> readStaffCard(service, scanner);
                    case "6" -> readLecturerLoad(service, scanner);
                    case "7" -> readProjectInvolvement(service, scanner);
                    case "8" -> readAttachment(service, scanner);
                    case "0" -> {
                        System.out.println("Завершение работы.");
                        return;
                    }
                    default -> System.out.println("Неизвестная команда: " + choice);
                }
            } catch (RuntimeException error) {
                System.out.println("Ошибка: " + error.getMessage());
            }
        }
    }

    private static void readInstituteReport(UniversityService service, Scanner scanner) {
        System.out.print("Факультет: ");
        String faculty = scanner.nextLine().trim();
        System.out.print("Кафедра: ");
        String institute = scanner.nextLine().trim();
        System.out.println(service.buildInstituteReport(faculty, institute));
    }

    private static void readStaffCard(UniversityService service, Scanner scanner) {
        System.out.print("Социальный код: ");
        System.out.println(service.buildStaffCard(scanner.nextLine().trim()));
    }

    private static void readLecturerLoad(UniversityService service, Scanner scanner) {
        System.out.print("Социальный код преподавателя: ");
        int load = service.getLecturerWeeklyLoad(scanner.nextLine().trim());
        System.out.println("Учебная нагрузка: " + load + " ч/нед");
    }

    private static void readProjectInvolvement(UniversityService service, Scanner scanner) {
        System.out.print("Социальный код научного сотрудника: ");
        String ssn = scanner.nextLine().trim();
        System.out.print("Название проекта: ");
        String project = scanner.nextLine().trim();
        System.out.print("Количество часов: ");
        int hours = Integer.parseInt(scanner.nextLine().trim());
        var participation = service.involveInProject(ssn, project, hours);
        System.out.println("Создана связь участия: " + participation);
    }

    private static void readAttachment(UniversityService service, Scanner scanner) {
        System.out.print("Социальный код научного сотрудника: ");
        String ssn = scanner.nextLine().trim();
        System.out.print("Факультет: ");
        String faculty = scanner.nextLine().trim();
        System.out.print("Кафедра: ");
        String institute = scanner.nextLine().trim();
        service.attachStaffToInstitute(ssn, faculty, institute);
        System.out.println("Сотрудник прикреплён к кафедре.");
    }

    // ------------------------------------------------------------------
    // Оформление
    // ------------------------------------------------------------------

    private static void printHeader(University university) {
        System.out.println("=".repeat(WIDTH));
        System.out.println(center("УНИВЕРСИТЕТСКАЯ ИНФОРМАЦИОННАЯ СИСТЕМА"));
        System.out.println(center(university.getName()));
        System.out.println("-".repeat(WIDTH));
        System.out.println(center("Java " + System.getProperty("java.version")
                + " · лабораторная работа №10 · UML"));
        System.out.println("=".repeat(WIDTH));
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("[" + title + "]");
    }

    private static String center(String text) {
        int padding = Math.max(0, (WIDTH - text.length()) / 2);
        return " ".repeat(padding) + text;
    }
}
