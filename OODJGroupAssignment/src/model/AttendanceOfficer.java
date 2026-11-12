package model;

public class AttendanceOfficer extends User {

    public AttendanceOfficer(
            String userId, 
            String userUsername, 
            String userPassword, 
            String userName, 
            String userEmail) {
        super(userId, userUsername, userPassword, userName, userEmail);
    }

    @Override
    public String getRole() {
        return ATTENDANCE;
    }

    @Override
    public String[] getMenuOptions() {
        return new String[]{"Manage Attendance", "Attendance Records", "Attendance Report"};
    }
}
