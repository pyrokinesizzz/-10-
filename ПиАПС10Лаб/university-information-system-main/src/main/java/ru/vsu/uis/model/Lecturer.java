package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Преподаватель — научный сотрудник, ведущий учебные курсы.
 */
public class Lecturer extends ResearchStaff {

    private final List<Course> courses = new ArrayList<>();

    public Lecturer(String socialSecurityNumber, String name, String email,
                    String researchArea, Institute institute) {
        super(socialSecurityNumber, name, email, researchArea, institute);
    }

    /**
     * Назначить преподавателя на курс. Операция идемпотентна.
     */
    public void teachCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Не указан курс");
        }
        if (courses.contains(course)) {
            return;
        }
        courses.add(course);
        course.addLecturer(this);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public int getWeeklyLoad() {
        int load = 0;
        for (Course course : courses) {
            load += course.getWeeklyDuration();
        }
        return load;
    }

    @Override
    public String getRole() {
        return "Преподаватель";
    }

    @Override
    public String getCard() {
        return super.getCard() + " | курсов: " + courses.size();
    }
}
