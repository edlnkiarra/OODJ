package model;

public class Administrator extends User {

    public Administrator(
            String userId, 
            String userUsername, 
            String userPassword, 
            String userName, 
            String userEmail) {
        super(userId, userUsername, userPassword, userName, userEmail);
    }

    @Override
    public String getRole() {
        return ADMIN;
    }

    @Override
    public String[] getMenuOptions() {
        return new String[]{"Manage Staff", "Manage Students", "Payment Records"};
    }
}
