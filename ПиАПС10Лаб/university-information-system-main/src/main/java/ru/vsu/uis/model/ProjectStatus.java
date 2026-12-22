package ru.vsu.uis.model;

/**
 * Жизненный цикл проекта (состояния диаграммы состояний).
 */
public enum ProjectStatus {

    CREATED("Создан"),
    RECRUITING("Набор участников"),
    ACTIVE("Выполняется"),
    SUSPENDED("Приостановлен"),
    FINISHED("Завершён");

    private final String caption;

    ProjectStatus(String caption) {
        this.caption = caption;
    }

    public String getCaption() {
        return caption;
    }

    @Override
    public String toString() {
        return caption;
    }
}
