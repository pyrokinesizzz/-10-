package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Университет — корень модели.
 *
 * <p>Состоит из факультетов (композиция), хранит реестр сотрудников,
 * реестры проектов и учебных курсов.</p>
 */
public class University {

    private final String name;
    private final List<Faculty> faculties = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();
    private final List<Project> projects = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();

    public University(String name) {
        this.name = Employee.requireText(name, "name");
    }

    public String getName() {
        return name;
    }

    /**
     * Добавить факультет. Название факультета должно быть уникальным.
     */
    public Faculty addFaculty(String facultyName) {
        String normalizedName = Employee.requireText(facultyName, "facultyName");
        if (findFaculty(normalizedName) != null) {
            throw new IllegalArgumentException("Факультет уже существует: " + normalizedName);
        }
        Faculty faculty = new Faculty(normalizedName);
        faculties.add(faculty);
        return faculty;
    }

    public List<Faculty> getFaculties() {
        return Collections.unmodifiableList(faculties);
    }

    public Faculty findFaculty(String facultyName) {
        for (Faculty faculty : faculties) {
            if (faculty.getName().equalsIgnoreCase(facultyName)) {
                return faculty;
            }
        }
        return null;
    }

    /**
     * Принять сотрудника в университет. Социальный код должен быть уникальным.
     */
    public void addEmployee(Employee employee) {
        Objects.requireNonNull(employee, "employee");
        if (findEmployee(employee.getSocialSecurityNumber()) != null) {
            throw new IllegalArgumentException(
                    "Сотрудник с социальным кодом уже существует: "
                            + employee.getSocialSecurityNumber());
        }
        employees.add(employee);
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public Employee findEmployee(String socialSecurityNumber) {
        for (Employee employee : employees) {
            if (employee.getSocialSecurityNumber().equals(socialSecurityNumber)) {
                return employee;
            }
        }
        return null;
    }

    /**
     * Добавить проект. Название проекта используется как ключ поиска.
     */
    public void addProject(Project project) {
        Objects.requireNonNull(project, "project");
        if (findProject(project.getName()) != null) {
            throw new IllegalArgumentException("Проект уже существует: " + project.getName());
        }
        projects.add(project);
    }

    public List<Project> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    public Project findProject(String projectName) {
        for (Project project : projects) {
            if (project.getName().equalsIgnoreCase(projectName)) {
                return project;
            }
        }
        return null;
    }

    /**
     * Добавить учебный курс. Номер курса должен быть уникальным.
     */
    public void addCourse(Course course) {
        Objects.requireNonNull(course, "course");
        if (findCourse(course.getNumber()) != null) {
            throw new IllegalArgumentException("Курс уже существует: " + course.getNumber());
        }
        courses.add(course);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public Course findCourse(String number) {
        for (Course course : courses) {
            if (course.getNumber().equalsIgnoreCase(number)) {
                return course;
            }
        }
        return null;
    }

    /**
     * Производный атрибут: общее число сотрудников университета.
     */
    public int getNumberOfEmployees() {
        return employees.size();
    }

    @Override
    public String toString() {
        return "Университет «" + name + "»";
    }
}
