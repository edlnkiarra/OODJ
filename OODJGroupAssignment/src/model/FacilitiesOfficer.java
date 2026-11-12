package model;

public class FacilitiesOfficer extends User {

    public FacilitiesOfficer(
            String userId, 
            String userUsername, 
            String userPassword, 
            String userName, 
            String userEmail) {
        super(userId, userUsername, userPassword, userName, userEmail);
    }

    @Override
    public String getRole() {
        return FACILITIES;
    }

    @Override
    public String[] getMenuOptions() {
        return new String[]{"Equipment Inventory", "Facility Problems", "Stock Reports"};
    }
}
