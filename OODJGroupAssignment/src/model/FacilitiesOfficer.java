package model;

public class FacilitiesOfficer extends Staff {
    public FacilitiesOfficer(String id, String name, String email, String password, double salary) {
        super(id, name, email, password, Role.FACILITIES_OFFICER, salary);
    }

    @Override
    public String getMenu() {
        return "Facilities Officer Dashboard - " + getName();
    }
}
