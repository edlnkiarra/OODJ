package model;

public class Student extends User {

    public Student(
            String userId, 
            String userUsername, 
            String userPassword, 
            String userName, 
            String userEmail) {
        super(userId, userUsername, userPassword, userName, userEmail);
    }

    @Override
    public String getRole() {
        return STUDENT;
    }

    @Override
    public String[] getMenuOptions() {
        return new String[]{"Book Classes", "Manage Payment", "Instructor Rating"};
    }
}
