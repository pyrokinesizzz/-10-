package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Факультет: название, декан и кафедры (композиция).
 *
 * <p>Декан — роль сотрудника, а не отдельный класс. Деканом может быть только
 * научный сотрудник (включая преподавателя).</p>
 */
public class Faculty {

    private final String name;
    private Employee dean;
    private final List<Institute> institutes = new ArrayList<>();

    Faculty(String name) {
        this.name = Employee.requireText(name, "name");
    }

    public String getName() {
        return name;
    }

    public Employee getDean() {
        return dean;
    }

    /**
     * Назначить декана. Деканом может быть только научный сотрудник.
     */
    public void setDean(Employee dean) {
        if (dean != null && !(dean instanceof ResearchStaff)) {
            throw new IllegalArgumentException("Деканом может быть только научный сотрудник");
        }
        this.dean = dean;
    }

    /**
     * Открыть кафедру в составе факультета.
     */
    public Institute addInstitute(String instituteName, String address) {
        String normalizedName = Employee.requireText(instituteName, "instituteName");
        if (findInstitute(normalizedName) != null) {
            throw new IllegalArgumentException("Кафедра уже существует: " + normalizedName);
        }
        Institute institute = new Institute(normalizedName, address);
        institutes.add(institute);
        return institute;
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    public Institute findInstitute(String instituteName) {
        for (Institute institute : institutes) {
            if (institute.getName().equalsIgnoreCase(instituteName)) {
                return institute;
            }
        }
        return null;
    }

    /**
     * Число сотрудников факультета без повторного учёта.
     */
    public int getEmployeeCount() {
        Set<Employee> employees = new LinkedHashSet<>();
        if (dean != null) {
            employees.add(dean);
        }
        for (Institute institute : institutes) {
            employees.addAll(institute.getStaff());
        }
        return employees.size();
    }

    @Override
    public String toString() {
        return "Факультет «" + name + "»";
    }
}
