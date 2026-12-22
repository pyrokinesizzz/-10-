package ru.vsu.uis.model;

/**
 * Административный персонал университета.
 */
public class AdministrativeStaff extends Employee {

    private final String position;

    public AdministrativeStaff(String socialSecurityNumber, String name, String email,
                               String position) {
        super(socialSecurityNumber, name, email);
        this.position = requireText(position, "position");
    }

    public String getPosition() {
        return position;
    }

    @Override
    public String getRole() {
        return "Административный сотрудник";
    }

    @Override
    public String getCard() {
        return super.getCard() + " | должность: " + position;
    }
}
