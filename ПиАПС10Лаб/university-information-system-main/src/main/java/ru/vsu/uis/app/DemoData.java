package ru.vsu.uis.app;

import java.time.LocalDate;

import ru.vsu.uis.model.Faculty;
import ru.vsu.uis.model.Institute;
import ru.vsu.uis.model.Lecturer;
import ru.vsu.uis.model.Project;
import ru.vsu.uis.model.ResearchStaff;
import ru.vsu.uis.model.University;
import ru.vsu.uis.service.UniversityService;

/**
 * Демонстрационные данные и сценарий, покрывающий все прецеденты.
 */
public final class DemoData {

    private DemoData() {
    }

    public static UniversityService build() {
        University university =
                new University("Воронежский государственный университет");
        UniversityService service = new UniversityService(university);

        // UC1–UC2. Справочник факультетов и кафедр.
        Faculty fkn = service.createFaculty("Факультет компьютерных наук");
        Faculty pmm = service.createFaculty(
                "Факультет прикладной математики и механики");
        Institute sp = service.createInstitute(fkn.getName(),
                "Кафедра системного программирования",
                "Воронеж, Университетская пл., 1, к. 316");
        Institute mo = service.createInstitute(fkn.getName(),
                "Кафедра математического обеспечения ЭВМ",
                "Воронеж, Университетская пл., 1, к. 220");
        service.createInstitute(pmm.getName(), "Кафедра механики",
                "Воронеж, Университетская пл., 1, к. 410");

        // UC4. Административный персонал.
        service.hireAdministrativeStaff("102-002-002",
                "Петрова Ольга Николаевна", "petrova@vsu.ru",
                "специалист по кадрам");
        service.hireAdministrativeStaff("103-003-003",
                "Морозов Дмитрий Викторович", "morozov@vsu.ru",
                "инженер-программист");

        // UC3 и UC5. Научные сотрудники и декан.
        ResearchStaff sokolov = service.hireResearchStaff("101-001-001",
                "Соколов Андрей Петрович", "sokolov@vsu.ru",
                "системное программирование", fkn.getName(), sp.getName());
        service.appointDean(sokolov.getSocialSecurityNumber(), fkn.getName());
        service.hireResearchStaff("201-101-101",
                "Иванов Иван Иванович", "ivanov@vsu.ru",
                "компиляторы и статический анализ", fkn.getName(), sp.getName());
        ResearchStaff kuznetsov = service.hireResearchStaff("203-103-103",
                "Кузнецов Пётр Олегович", "kuznetsov@vsu.ru",
                "распределённые системы", fkn.getName(), sp.getName());
        service.hireResearchStaff("204-104-104",
                "Новиков Михаил Сергеевич", "novikov@vsu.ru",
                "математическое моделирование", pmm.getName(), "Кафедра механики");

        // UC3, альтернативный поток: преподаватель.
        Lecturer sidorova = service.hireLecturer("202-102-102",
                "Сидорова Анна Сергеевна", "sidorova@vsu.ru",
                "машинное обучение", fkn.getName(), sp.getName());

        // UC6. Прикрепление к ещё одной кафедре.
        service.attachStaffToInstitute(kuznetsov.getSocialSecurityNumber(),
                fkn.getName(), mo.getName());

        // UC7. Проекты.
        LocalDate projectStart = LocalDate.of(2025, 2, 1);
        Project compiler = service.createProject(
                "Разработка компилятора учебного языка",
                projectStart, LocalDate.of(2025, 6, 30));
        Project analytics = service.createProject("Анализ данных в образовании",
                LocalDate.of(2025, 3, 15), LocalDate.of(2025, 12, 15));

        // UC8. Вовлечение в проекты.
        service.involveInProject(sokolov.getSocialSecurityNumber(),
                compiler.getName(), 60);
        service.involveInProject("201-101-101", compiler.getName(), 120);
        service.involveInProject(kuznetsov.getSocialSecurityNumber(),
                compiler.getName(), 80);
        service.involveInProject(sidorova.getSocialSecurityNumber(),
                analytics.getName(), 60);

        // UC10–UC11. Курсы и преподаватели.
        service.createCourse("CS-101", "Программирование на Java", 6);
        service.createCourse("CS-205", "Компиляторы", 4);
        service.createCourse("DS-110", "Введение в анализ данных", 4);
        service.assignLecturerToCourse(sidorova.getSocialSecurityNumber(), "CS-101");
        service.assignLecturerToCourse(sidorova.getSocialSecurityNumber(), "DS-110");

        // UC9. Жизненный цикл проектов.
        service.startProject(compiler.getName());
        service.suspendProject(compiler.getName());
        service.resumeProject(compiler.getName());
        service.finishProject(compiler.getName());
        service.startProject(analytics.getName());
        service.suspendProject(analytics.getName());

        return service;
    }
}
