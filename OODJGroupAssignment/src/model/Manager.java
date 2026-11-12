package model;

public class Manager extends User {
    
    public Manager(
            String userId, 
            String userUsername, 
            String userPassword, 
            String userName, 
            String userEmail) {
        super(userId, userUsername, userPassword, userName, userEmail);
    }

    @Override 
    public String getRole() { 
        return MANAGER; 
    }

    @Override 
    public String[] getMenuOptions() { 
        return new String[]{"Manage Administrators", "Staff Report", "Revenue Report"}; 
    }
}
