package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Учебный курс: уникальный номер, название, недельная нагрузка и преподаватели.
 */
public class Course {

    private final String number;
    private final String name;
    private int weeklyDuration;
    private final List<Lecturer> lecturers = new ArrayList<>();

    public Course(String number, String name, int weeklyDuration) {
        this.number = Employee.requireText(number, "number");
        this.name = Employee.requireText(name, "name");
        setWeeklyDuration(weeklyDuration);
    }

    public String getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public int getWeeklyDuration() {
        return weeklyDuration;
    }

    public void setWeeklyDuration(int weeklyDuration) {
        if (weeklyDuration <= 0) {
            throw new IllegalArgumentException(
                    "Количество часов в неделю должно быть положительным");
        }
        this.weeklyDuration = weeklyDuration;
    }

    public List<Lecturer> getLecturers() {
        return Collections.unmodifiableList(lecturers);
    }

    /**
     * Служебный метод: вызывается только {@link Lecturer#teachCourse}.
     */
    void addLecturer(Lecturer lecturer) {
        if (!lecturers.contains(lecturer)) {
            lecturers.add(lecturer);
        }
    }

    @Override
    public String toString() {
        return number + " «" + name + "» (" + weeklyDuration + " ч/нед)";
    }
}
