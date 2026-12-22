package ru.vsu.uis.service;

import java.time.LocalDate;
import java.util.List;

import ru.vsu.uis.model.AdministrativeStaff;
import ru.vsu.uis.model.Course;
import ru.vsu.uis.model.Employee;
import ru.vsu.uis.model.Faculty;
import ru.vsu.uis.model.Institute;
import ru.vsu.uis.model.Lecturer;
import ru.vsu.uis.model.Project;
import ru.vsu.uis.model.ProjectParticipation;
import ru.vsu.uis.model.ResearchStaff;
import ru.vsu.uis.model.University;

/**
 * Сервисный слой — контроллер прецедентов использования.
 *
 * <p>Каждый метод сервиса реализует шаг одного из прецедентов диаграммы
 * {@code docs/diagrams/01-use-case.puml}. Методы, которые вызываются на
 * диаграмме последовательностей, существуют в этом классе и в классах модели.</p>
 */
public class UniversityService {

    private final University university;

    public UniversityService(University university) {
        this.university = university;
    }

    public University getUniversity() {
        return university;
    }

    public List<Faculty> getFaculties() {
        return university.getFaculties();
    }

    public List<Employee> getEmployees() {
        return university.getEmployees();
    }

    public List<Project> getProjects() {
        return university.getProjects();
    }

    public List<Course> getCourses() {
        return university.getCourses();
    }

    // ------------------------------------------------------------------
    // UC1–UC2. Справочник факультетов и кафедр
    // ------------------------------------------------------------------

    /**
     * UC1 «Создать факультет».
     */
    public Faculty createFaculty(String facultyName) {
        return university.addFaculty(facultyName);
    }

    /**
     * UC2 «Открыть кафедру».
     */
    public Institute createInstitute(String facultyName, String instituteName, String address) {
        return findFaculty(facultyName).addInstitute(instituteName, address);
    }

    // ------------------------------------------------------------------
    // UC3–UC5. Приём сотрудников и назначение декана
    // ------------------------------------------------------------------

    /**
     * UC3 «Принять научного сотрудника» — основной поток.
     */
    public ResearchStaff hireResearchStaff(String socialSecurityNumber, String name, String email,
                                           String researchArea, String facultyName,
                                           String instituteName) {
        requireUniqueSsn(socialSecurityNumber);
        Institute institute = findInstitute(facultyName, instituteName);
        ResearchStaff staff = new ResearchStaff(socialSecurityNumber, name, email,
                researchArea, institute);
        university.addEmployee(staff);
        return staff;
    }

    /**
     * UC3 «Принять научного сотрудника» — альтернативный поток:
     * научный сотрудник, который сразу ведёт учебные курсы.
     */
    public Lecturer hireLecturer(String socialSecurityNumber, String name, String email,
                                 String researchArea, String facultyName, String instituteName) {
        requireUniqueSsn(socialSecurityNumber);
        Institute institute = findInstitute(facultyName, instituteName);
        Lecturer lecturer = new Lecturer(socialSecurityNumber, name, email,
                researchArea, institute);
        university.addEmployee(lecturer);
        return lecturer;
    }

    /**
     * UC4 «Принять административного сотрудника».
     */
    public AdministrativeStaff hireAdministrativeStaff(String socialSecurityNumber, String name,
                                                       String email, String position) {
        requireUniqueSsn(socialSecurityNumber);
        AdministrativeStaff staff = new AdministrativeStaff(socialSecurityNumber, name,
                email, position);
        university.addEmployee(staff);
        return staff;
    }

    /**
     * UC5 «Назначить декана». Деканом может быть только научный сотрудник,
     * который ещё не возглавляет другой факультет.
     */
    public void appointDean(String socialSecurityNumber, String facultyName) {
        Employee employee = findEmployee(socialSecurityNumber);
        if (!(employee instanceof ResearchStaff researchStaff)) {
            throw new IllegalStateException(
                    "Деканом может быть только научный сотрудник: " + employee.getName());
        }
        Faculty faculty = findFaculty(facultyName);
        for (Faculty other : university.getFaculties()) {
            if (other != faculty && researchStaff.equals(other.getDean())) {
                throw new IllegalStateException("Сотрудник уже возглавляет факультет "
                        + other.getName());
            }
        }
        faculty.setDean(researchStaff);
    }

    // ------------------------------------------------------------------
    // UC6. Прикрепление к кафедре
    // ------------------------------------------------------------------

    /**
     * UC6 «Прикрепить научного сотрудника к кафедре».
     */
    public void attachStaffToInstitute(String socialSecurityNumber, String facultyName,
                                       String instituteName) {
        ResearchStaff staff = findResearchStaff(socialSecurityNumber);
        Institute institute = findInstitute(facultyName, instituteName);
        staff.attachTo(institute);
    }

    // ------------------------------------------------------------------
    // UC7–UC9. Проекты
    // ------------------------------------------------------------------

    /**
     * UC7 «Создать проект».
     */
    public Project createProject(String name, LocalDate startDate, LocalDate endDate) {
        Project project = new Project(name, startDate, endDate);
        university.addProject(project);
        return project;
    }

    /**
     * UC8 «Вовлечь научного сотрудника в проект».
     */
    public ProjectParticipation involveInProject(String socialSecurityNumber,
                                                 String projectName, int hours) {
        ResearchStaff staff = findResearchStaff(socialSecurityNumber);
        Project project = findProject(projectName);
        return staff.joinProject(project, hours);
    }

    /**
     * UC9 «Управлять жизненным циклом проекта».
     */
    public void startProject(String projectName) {
        findProject(projectName).start();
    }

    public void suspendProject(String projectName) {
        findProject(projectName).suspend();
    }

    public void resumeProject(String projectName) {
        findProject(projectName).resume();
    }

    public void finishProject(String projectName) {
        findProject(projectName).finish();
    }

    // ------------------------------------------------------------------
    // UC10–UC12. Курсы и учебная нагрузка
    // ------------------------------------------------------------------

    /**
     * UC10 «Создать учебный курс».
     */
    public Course createCourse(String number, String name, int weeklyDuration) {
        Course course = new Course(number, name, weeklyDuration);
        university.addCourse(course);
        return course;
    }

    /**
     * UC11 «Назначить преподавателя на курс».
     */
    public void assignLecturerToCourse(String socialSecurityNumber, String courseNumber) {
        Employee employee = findEmployee(socialSecurityNumber);
        if (!(employee instanceof Lecturer lecturer)) {
            throw new IllegalStateException(
                    "Сотрудник не является преподавателем: " + employee.getName());
        }
        lecturer.teachCourse(findCourse(courseNumber));
    }

    /**
     * UC12 «Просмотреть учебную нагрузку».
     */
    public int getLecturerWeeklyLoad(String socialSecurityNumber) {
        Employee employee = findEmployee(socialSecurityNumber);
        if (!(employee instanceof Lecturer lecturer)) {
            throw new IllegalStateException(
                    "Сотрудник не является преподавателем: " + employee.getName());
        }
        return lecturer.getWeeklyLoad();
    }

    // ------------------------------------------------------------------
    // UC13–UC15. Отчёты и просмотр реестров
    // ------------------------------------------------------------------

    /**
     * UC13 «Сформировать отчёт по кафедре».
     */
    public String buildInstituteReport(String facultyName, String instituteName) {
        Faculty faculty = findFaculty(facultyName);
        Institute institute = findInstitute(facultyName, instituteName);
        StringBuilder report = new StringBuilder();
        report.append("Кафедра: ").append(institute.getName()).append('\n');
        report.append("Факультет: ").append(faculty.getName()).append('\n');
        report.append("Адрес: ").append(institute.getAddress()).append('\n');
        report.append("Декан: ").append(
                faculty.getDean() == null ? "не назначен" : faculty.getDean().getName())
                .append('\n');
        report.append("Сотрудников на кафедре: ").append(institute.getStaff().size())
                .append('\n');
        for (ResearchStaff staff : institute.getStaff()) {
            report.append("  - ").append(staff.getName())
                    .append(": проектов ").append(staff.getParticipations().size())
                    .append(", часов ").append(staff.getTotalHours());
            if (staff instanceof Lecturer lecturer) {
                report.append(", курсов ").append(lecturer.getCourses().size())
                        .append(", нагрузка ").append(lecturer.getWeeklyLoad())
                        .append(" ч/нед");
            }
            report.append('\n');
        }
        return report.toString();
    }

    /**
     * UC14 «Получить сведения о сотруднике».
     */
    public String buildStaffCard(String socialSecurityNumber) {
        Employee employee = findEmployee(socialSecurityNumber);
        StringBuilder card = new StringBuilder(employee.getCard());
        for (Faculty faculty : university.getFaculties()) {
            if (employee.equals(faculty.getDean())) {
                card.append("\n  декан факультета: ").append(faculty.getName());
            }
        }
        if (employee instanceof ResearchStaff staff) {
            card.append("\n  кафедры:");
            if (staff.getInstitutes().isEmpty()) {
                card.append(" нет");
            }
            for (Institute institute : staff.getInstitutes()) {
                card.append("\n    - ").append(institute.getName());
            }
            card.append("\n  проекты:");
            if (staff.getParticipations().isEmpty()) {
                card.append(" нет");
            }
            for (ProjectParticipation participation : staff.getParticipations()) {
                card.append("\n    - ").append(participation.getProject().getName())
                        .append(", ").append(participation.getHours()).append(" ч");
            }
            if (employee instanceof Lecturer lecturer) {
                card.append("\n  курсы:");
                if (lecturer.getCourses().isEmpty()) {
                    card.append(" нет");
                }
                for (Course course : lecturer.getCourses()) {
                    card.append("\n    - ").append(course);
                }
                card.append("\n  учебная нагрузка: ")
                        .append(lecturer.getWeeklyLoad()).append(" ч/нед");
            }
        }
        return card.toString();
    }

    /**
     * UC15 «Просмотреть реестры проектов и курсов».
     */
    public String buildRegistryReport() {
        StringBuilder report = new StringBuilder();
        report.append("Проекты:").append('\n');
        if (university.getProjects().isEmpty()) {
            report.append("  нет").append('\n');
        }
        for (Project project : university.getProjects()) {
            report.append("  - ").append(project.getName())
                    .append(": ").append(project.getStartDate())
                    .append(" — ").append(project.getEndDate())
                    .append(", статус «").append(project.getStatus())
                    .append("», участников ").append(project.getParticipants().size())
                    .append(", часов ").append(project.getTotalHours())
                    .append('\n');
        }
        report.append("Курсы:").append('\n');
        if (university.getCourses().isEmpty()) {
            report.append("  нет").append('\n');
        }
        for (Course course : university.getCourses()) {
            report.append("  - ").append(course);
            if (course.getLecturers().isEmpty()) {
                report.append(" — преподаватели не назначены");
            } else {
                report.append(" — преподаватели: ");
                for (int i = 0; i < course.getLecturers().size(); i++) {
                    if (i > 0) {
                        report.append(", ");
                    }
                    report.append(course.getLecturers().get(i).getName());
                }
            }
            report.append('\n');
        }
        return report.toString();
    }

    // ------------------------------------------------------------------
    // Поиск
    // ------------------------------------------------------------------

    public Faculty findFaculty(String facultyName) {
        Faculty faculty = university.findFaculty(facultyName);
        if (faculty == null) {
            throw new IllegalArgumentException("Факультет не найден: " + facultyName);
        }
        return faculty;
    }

    public Institute findInstitute(String facultyName, String instituteName) {
        Institute institute = findFaculty(facultyName).findInstitute(instituteName);
        if (institute == null) {
            throw new IllegalArgumentException("Кафедра не найдена: " + instituteName);
        }
        return institute;
    }

    public Employee findEmployee(String socialSecurityNumber) {
        Employee employee = university.findEmployee(socialSecurityNumber);
        if (employee == null) {
            throw new IllegalArgumentException(
                    "Сотрудник не найден: " + socialSecurityNumber);
        }
        return employee;
    }

    public ResearchStaff findResearchStaff(String socialSecurityNumber) {
        Employee employee = findEmployee(socialSecurityNumber);
        if (!(employee instanceof ResearchStaff staff)) {
            throw new IllegalArgumentException(
                    "Сотрудник не является научным сотрудником: "
                            + socialSecurityNumber);
        }
        return staff;
    }

    public Project findProject(String projectName) {
        Project project = university.findProject(projectName);
        if (project == null) {
            throw new IllegalArgumentException("Проект не найден: " + projectName);
        }
        return project;
    }

    public Course findCourse(String number) {
        Course course = university.findCourse(number);
        if (course == null) {
            throw new IllegalArgumentException("Курс не найден: " + number);
        }
        return course;
    }

    private void requireUniqueSsn(String socialSecurityNumber) {
        if (university.findEmployee(socialSecurityNumber) != null) {
            throw new IllegalArgumentException(
                    "Сотрудник с социальным кодом уже существует: "
                            + socialSecurityNumber);
        }
    }
}
