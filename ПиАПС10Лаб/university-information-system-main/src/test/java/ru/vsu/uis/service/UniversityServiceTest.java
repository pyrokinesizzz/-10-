package ru.vsu.uis.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.vsu.uis.model.AdministrativeStaff;
import ru.vsu.uis.model.Employee;
import ru.vsu.uis.model.Faculty;
import ru.vsu.uis.model.Institute;
import ru.vsu.uis.model.Lecturer;
import ru.vsu.uis.model.Project;
import ru.vsu.uis.model.ProjectParticipation;
import ru.vsu.uis.model.ProjectStatus;
import ru.vsu.uis.model.ResearchStaff;
import ru.vsu.uis.model.University;

class UniversityServiceTest {

    private UniversityService service;
    private University university;
    private Faculty faculty;
    private Institute institute;

    @BeforeEach
    void setUp() {
        university = new University("Тестовый университет");
        service = new UniversityService(university);
        faculty = service.createFaculty("Факультет компьютерных наук");
        institute = service.createInstitute(faculty.getName(),
                "Кафедра системного программирования", "Воронеж, ул. Университетская, 1");
    }

    @Test
    void staffHierarchyAndRolesAreImplemented() {
        ResearchStaff researcher = service.hireResearchStaff("R-1", "Иван Иванов",
                "ivanov@example.ru", "компиляторы", faculty.getName(), institute.getName());
        Lecturer lecturer = service.hireLecturer("L-1", "Анна Сидорова",
                "sidorova@example.ru", "машинное обучение", faculty.getName(),
                institute.getName());
        AdministrativeStaff admin = service.hireAdministrativeStaff("A-1",
                "Ольга Петрова", "petrova@example.ru", "специалист по кадрам");

        assertEquals("Научный сотрудник", researcher.getRole());
        assertEquals("Преподаватель", lecturer.getRole());
        assertEquals("Административный сотрудник", admin.getRole());
        assertInstanceOf(ResearchStaff.class, lecturer);
        assertInstanceOf(Employee.class, admin);
        assertEquals(3, university.getNumberOfEmployees());
        assertTrue(researcher.getInstitutes().contains(institute));
    }

    @Test
    void facultyAndInstituteNamesAreUnique() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createFaculty(faculty.getName()));
        assertThrows(IllegalArgumentException.class,
                () -> service.createInstitute(faculty.getName(), institute.getName(), "другой адрес"));
        assertEquals(1, service.getFaculties().size());
        assertEquals(1, faculty.getInstitutes().size());
    }

    @Test
    void researchStaffHiringIsAttachedAndRejectsDuplicateSsn() {
        ResearchStaff staff = service.hireResearchStaff("R-2", "Пётр Кузнецов",
                "kuznetsov@example.ru", "распределённые системы",
                faculty.getName(), institute.getName());

        assertTrue(staff.getInstitutes().contains(institute));
        assertSame(staff, institute.findStaff("R-2"));
        assertEquals(1, service.getEmployees().size());
        assertThrows(IllegalArgumentException.class,
                () -> service.hireResearchStaff("R-2", "Другой человек",
                        "other@example.ru", "другая область",
                        faculty.getName(), institute.getName()));
        assertEquals(1, service.getEmployees().size());
    }

    @Test
    void attachingToAnotherInstituteIsIdempotent() {
        Institute second = service.createInstitute(faculty.getName(),
                "Кафедра математического обеспечения ЭВМ", "другой корпус");
        ResearchStaff staff = service.hireResearchStaff("R-3", "Пётр Кузнецов",
                "kuznetsov@example.ru", "распределённые системы",
                faculty.getName(), institute.getName());

        service.attachStaffToInstitute("R-3", faculty.getName(), second.getName());
        service.attachStaffToInstitute("R-3", faculty.getName(), second.getName());

        assertEquals(2, staff.getInstitutes().size());
        assertEquals(1, second.getStaff().size());
        assertSame(staff, second.findStaff("R-3"));
    }

    @Test
    void deanMustBeResearchStaffAndCanHeadOnlyOneFaculty() {
        service.hireAdministrativeStaff("A-2", "Ольга Петрова",
                "petrova@example.ru", "специалист по кадрам");
        assertThrows(IllegalStateException.class,
                () -> service.appointDean("A-2", faculty.getName()));

        service.hireResearchStaff("R-4", "Андрей Соколов", "sokolov@example.ru",
                "системное программирование", faculty.getName(), institute.getName());
        service.appointDean("R-4", faculty.getName());

        assertEquals("Андрей Соколов", faculty.getDean().getName());
        assertEquals(1, faculty.getEmployeeCount());

        Faculty second = service.createFaculty("Второй факультет");
        service.createInstitute(second.getName(), "Вторая кафедра", "адрес");
        assertThrows(IllegalStateException.class,
                () -> service.appointDean("R-4", second.getName()));
    }

    @Test
    void courseNumberIsUnique() {
        service.createCourse("CS-101", "Java", 6);
        assertThrows(IllegalArgumentException.class,
                () -> service.createCourse("CS-101", "Другой Java", 4));
        assertEquals(1, service.getCourses().size());
    }

    @Test
    void lecturerCanTeachSeveralCoursesAndLoadIsSummed() {
        Lecturer lecturer = service.hireLecturer("L-2", "Анна Сидорова",
                "sidorova@example.ru", "машинное обучение",
                faculty.getName(), institute.getName());
        service.createCourse("CS-101", "Java", 6);
        service.createCourse("DS-110", "Анализ данных", 4);

        service.assignLecturerToCourse("L-2", "CS-101");
        service.assignLecturerToCourse("L-2", "DS-110");
        service.assignLecturerToCourse("L-2", "CS-101");

        assertEquals(2, lecturer.getCourses().size());
        assertEquals(10, service.getLecturerWeeklyLoad("L-2"));
        assertEquals(10, lecturer.getWeeklyLoad());
    }

    @Test
    void nonLecturerCannotBeAssignedOrAskedForLoad() {
        service.hireResearchStaff("R-5", "Иван Иванов", "ivanov@example.ru",
                "компиляторы", faculty.getName(), institute.getName());
        service.createCourse("CS-101", "Java", 6);

        assertThrows(IllegalStateException.class,
                () -> service.assignLecturerToCourse("R-5", "CS-101"));
        assertThrows(IllegalStateException.class,
                () -> service.getLecturerWeeklyLoad("R-5"));
    }

    @Test
    void participationIsCreatedAndProjectHoursAreSummed() {
        service.hireResearchStaff("R-6", "Иван Иванов", "ivanov@example.ru",
                "компиляторы", faculty.getName(), institute.getName());
        Project project = service.createProject("Компилятор",
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 6, 30));

        ProjectParticipation participation =
                service.involveInProject("R-6", project.getName(), 120);

        assertEquals(120, participation.getHours());
        assertEquals(1, project.getParticipations().size());
        assertEquals(ProjectStatus.RECRUITING, project.getStatus());
        assertEquals(120, project.getTotalHours());
        assertTrue(project.getParticipants().get(0).getParticipations().contains(participation));
        assertThrows(IllegalStateException.class,
                () -> service.involveInProject("R-6", project.getName(), 40));
    }

    @Test
    void projectLifecycleTransitionsAreEnforced() {
        service.hireResearchStaff("R-7", "Иван Иванов", "ivanov@example.ru",
                "компиляторы", faculty.getName(), institute.getName());
        Project project = service.createProject("Компилятор",
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 6, 30));

        assertThrows(IllegalStateException.class,
                () -> service.startProject(project.getName()));
        service.involveInProject("R-7", project.getName(), 10);
        service.startProject(project.getName());
        assertEquals(ProjectStatus.ACTIVE, project.getStatus());
        service.suspendProject(project.getName());
        assertEquals(ProjectStatus.SUSPENDED, project.getStatus());
        service.resumeProject(project.getName());
        assertEquals(ProjectStatus.ACTIVE, project.getStatus());
        service.finishProject(project.getName());
        assertEquals(ProjectStatus.FINISHED, project.getStatus());

        assertThrows(IllegalStateException.class,
                () -> service.suspendProject(project.getName()));
        assertThrows(IllegalStateException.class,
                () -> service.involveInProject("R-7", project.getName(), 10));
    }

    @Test
    void projectValidationRejectsBadDatesAndHours() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createProject("Плохой проект",
                        LocalDate.of(2025, 6, 1), LocalDate.of(2025, 1, 1)));

        service.hireResearchStaff("R-8", "Иван Иванов", "ivanov@example.ru",
                "компиляторы", faculty.getName(), institute.getName());
        Project project = service.createProject("Проект",
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 6, 30));
        assertThrows(IllegalArgumentException.class,
                () -> service.involveInProject("R-8", project.getName(), 0));
    }

    @Test
    void duplicateProjectNameIsRejected() {
        service.createProject("Проект", LocalDate.of(2025, 2, 1),
                LocalDate.of(2025, 6, 30));
        assertThrows(IllegalArgumentException.class,
                () -> service.createProject("Проект", LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 2, 1)));
    }

    @Test
    void instituteReportContainsDeanStaffProjectsAndLoad() {
        service.hireResearchStaff("R-9", "Андрей Соколов", "sokolov@example.ru",
                "системное программирование", faculty.getName(), institute.getName());
        service.appointDean("R-9", faculty.getName());
        Lecturer lecturer = service.hireLecturer("L-9", "Анна Сидорова",
                "sidorova@example.ru", "машинное обучение",
                faculty.getName(), institute.getName());
        Project project = service.createProject("Анализ данных",
                LocalDate.of(2025, 3, 15), LocalDate.of(2025, 12, 15));
        service.involveInProject("L-9", project.getName(), 60);
        service.createCourse("DS-110", "Анализ данных", 4);
        service.assignLecturerToCourse("L-9", "DS-110");

        String report = service.buildInstituteReport(faculty.getName(),
                institute.getName());

        assertTrue(report.contains("Кафедра: Кафедра системного программирования"));
        assertTrue(report.contains("Декан: Андрей Соколов"));
        assertTrue(report.contains("Сотрудников на кафедре: 2"));
        assertTrue(report.contains(lecturer.getName()));
        assertTrue(report.contains("часов 60"));
        assertTrue(report.contains("курсов 1"));
        assertTrue(report.contains("нагрузка 4 ч/нед"));
    }

    @Test
    void staffCardShowsDeanRoleAndResearchData() {
        service.hireResearchStaff("R-10", "Андрей Соколов", "sokolov@example.ru",
                "системное программирование", faculty.getName(), institute.getName());
        service.appointDean("R-10", faculty.getName());

        String card = service.buildStaffCard("R-10");

        assertTrue(card.contains("Андрей Соколов"));
        assertTrue(card.contains("декан факультета: Факультет компьютерных наук"));
        assertTrue(card.contains("кафедры:"));
        assertTrue(card.contains("Кафедра системного программирования"));
    }

    @Test
    void staffCardShowsAdminPosition() {
        service.hireAdministrativeStaff("A-10", "Ольга Петрова",
                "petrova@example.ru", "специалист по кадрам");
        String card = service.buildStaffCard("A-10");
        assertTrue(card.contains("Административный сотрудник"));
        assertTrue(card.contains("должность: специалист по кадрам"));
    }

    @Test
    void registryReportShowsProjectsAndCourses() {
        service.createProject("Проект", LocalDate.of(2025, 2, 1),
                LocalDate.of(2025, 6, 30));
        service.createCourse("CS-101", "Java", 6);

        String report = service.buildRegistryReport();

        assertTrue(report.contains("Проект:"));
        assertTrue(report.contains("Проект"));
        assertTrue(report.contains("CS-101 «Java» (6 ч/нед)"));
        assertTrue(report.contains("преподаватели не назначены"));
    }

    @Test
    void unknownEntitiesProduceClearErrors() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findEmployee("нет-такого"));
        assertThrows(IllegalArgumentException.class,
                () -> service.findProject("Нет проекта"));
        assertThrows(IllegalArgumentException.class,
                () -> service.createInstitute("Нет факультета", "Кафедра", "адрес"));
        assertThrows(IllegalArgumentException.class,
                () -> service.findCourse("NO-1"));
        assertNull(university.findFaculty("Нет факультета"));
    }
}
