package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Кафедра: название, адрес и прикреплённые научные сотрудники.
 */
public class Institute {

    private final String name;
    private final String address;
    private final List<ResearchStaff> staff = new ArrayList<>();

    Institute(String name, String address) {
        this.name = Employee.requireText(name, "name");
        this.address = Employee.requireText(address, "address");
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public List<ResearchStaff> getStaff() {
        return Collections.unmodifiableList(staff);
    }

    /**
     * Служебный метод: вызывается только {@link ResearchStaff#attachTo}.
     */
    void addStaff(ResearchStaff researchStaff) {
        if (!staff.contains(researchStaff)) {
            staff.add(researchStaff);
        }
    }

    public ResearchStaff findStaff(String socialSecurityNumber) {
        for (ResearchStaff researchStaff : staff) {
            if (researchStaff.getSocialSecurityNumber().equals(socialSecurityNumber)) {
                return researchStaff;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Кафедра «" + name + "», " + address;
    }
}
