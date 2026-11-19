package model;

public class AttendanceOfficer extends Staff {
    public AttendanceOfficer(String id, String name, String email, String password, double salary) {
        super(id, name, email, password, Role.ATTENDANCE_OFFICER, salary);
    }

    @Override
    public String getMenu(){
        return "Attendance Officer Dashboard - " + getName();
    }
}
