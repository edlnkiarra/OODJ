package model;

public class Instructor extends User {
    private String specialty;

    public Instructor(
            String userId, 
            String userUsername, 
            String userPassword, 
            String userName,
            String userEmail, 
            String userSpecialty) {
        super(userId, userUsername, userPassword, userName, userEmail);
        specialty = userSpecialty;
    }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String newSpecialty) { specialty = newSpecialty; }

    @Override
    public String getRole() {
        return INSTRUCTOR;
    }

    @Override
    public String[] getMenuOptions() {
        return new String[]{"Manage Schedule", "Issue Facility Problem", "View Instructor Rating"};
    }

    // Instructor needs its own toFileString() because it has an extra field (specialty)
    @Override
    public String toFileString() {
        return super.toFileString() + "|" + specialty;
    }
}
