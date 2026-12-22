package ru.vsu.uis.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Проект: название, даты, жизненный цикл и участники с часами загрузки.
 *
 * <p>Жизненный цикл: {@link ProjectStatus#CREATED} → {@link ProjectStatus#RECRUITING}
 * → {@link ProjectStatus#ACTIVE} ⇄ {@link ProjectStatus#SUSPENDED} → {@link ProjectStatus#FINISHED}.</p>
 */
public class Project {

    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private ProjectStatus status = ProjectStatus.CREATED;
    private final List<ProjectParticipation> participations = new ArrayList<>();

    public Project(String name, LocalDate startDate, LocalDate endDate) {
        this.name = Employee.requireText(name, "name");
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Даты проекта обязательны");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Дата окончания не может быть раньше даты начала");
        }
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    /**
     * Вовлечь сотрудника в проект. Создаёт ассоциативный класс
     * {@link ProjectParticipation} и переводит проект в состояние набора участников.
     */
    public ProjectParticipation addParticipant(ResearchStaff staff, int hours) {
        Objects.requireNonNull(staff, "staff");
        if (status != ProjectStatus.CREATED && status != ProjectStatus.RECRUITING) {
            throw new IllegalStateException(
                    "Добавлять участников можно только в созданный проект или проект набора");
        }
        for (ProjectParticipation participation : participations) {
            if (participation.getStaff().equals(staff)) {
                throw new IllegalStateException(
                        "Сотрудник уже участвует в проекте: " + staff.getName());
            }
        }
        ProjectParticipation participation = new ProjectParticipation(staff, this, hours);
        participations.add(participation);
        staff.addParticipation(participation);
        if (status == ProjectStatus.CREATED) {
            status = ProjectStatus.RECRUITING;
        }
        return participation;
    }

    /**
     * Запустить проект. Нужен хотя бы один участник.
     */
    public void start() {
        if (status != ProjectStatus.RECRUITING) {
            throw new IllegalStateException(
                    "Запустить можно только проект в состоянии «Набор участников»");
        }
        if (participations.isEmpty()) {
            throw new IllegalStateException("В проекте нет участников");
        }
        status = ProjectStatus.ACTIVE;
    }

    public void suspend() {
        if (status != ProjectStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Приостановить можно только выполняющийся проект");
        }
        status = ProjectStatus.SUSPENDED;
    }

    public void resume() {
        if (status != ProjectStatus.SUSPENDED) {
            throw new IllegalStateException(
                    "Возобновить можно только приостановленный проект");
        }
        status = ProjectStatus.ACTIVE;
    }

    public void finish() {
        if (status != ProjectStatus.ACTIVE && status != ProjectStatus.SUSPENDED) {
            throw new IllegalStateException(
                    "Завершить можно только выполняющийся или приостановленный проект");
        }
        status = ProjectStatus.FINISHED;
    }

    public List<ProjectParticipation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    public List<ResearchStaff> getParticipants() {
        List<ResearchStaff> staff = new ArrayList<>();
        for (ProjectParticipation participation : participations) {
            staff.add(participation.getStaff());
        }
        return staff;
    }

    public int getTotalHours() {
        int total = 0;
        for (ProjectParticipation participation : participations) {
            total += participation.getHours();
        }
        return total;
    }

    @Override
    public String toString() {
        return "Проект «" + name + "» (" + startDate + "–" + endDate
                + ", " + status + ")";
    }
}
