package model;

/** Abstract parent of all roles (Abstraction + Inheritance + Polymorphism). */
public abstract class User {
    public static final String MANAGER = "MANAGER";
    public static final String ADMIN = "ADMINISTRATOR";
    public static final String INSTRUCTOR = "INSTRUCTOR";
    public static final String STUDENT = "STUDENT";
    public static final String FACILITIES = "FACILITIES_OFFICER";
    public static final String ATTENDANCE = "ATTENDANCE_OFFICER";

    private String id;
    private String username;
    private String password;
    private String name;
    private String email;

    protected User(
            String userId, 
            String userUsername, 
            String userPassword, 
            String userName, 
            String userEmail) {
        id = userId;
        username = userUsername;
        password = userPassword;
        name = userName;
        email = userEmail;
    }

    // Abstract method (wajib dibuat di setiap subclass/role nanti)
    public abstract String getRole();
    public abstract String[] getMenuOptions();

    // Getter Methods
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    // Setter Methods 
    public void setUsername(String newUsername) { username = newUsername; }
    public void setPassword(String newPassword) { password = newPassword; }
    public void setName(String newName) { name = newName; }
    public void setEmail(String newEmail) { email = newEmail; }

    // Set into text file
    public String toFileString() {
        return String.join("|", id, username, password, name, email, getRole());
    }
    
    public static String idPrefix(String role) {
    // Example: "STUDENT".substring(0, 3) = "STU"
    return role.substring(0, 3);
}

public static User create(
        String role, 
        String id, 
        String username, 
        String password, 
        String name, 
        String email, 
        String specialty) {
    if (role.equals(MANAGER)) {
        return new Manager(id, username, password, name, email);
    }
    if (role.equals(ADMIN)) {
        return new Administrator(id, username, password, name, email);
    }
    if (role.equals(INSTRUCTOR)) {
        return new Instructor(id, username, password, name, email, specialty);
    }
    if (role.equals(STUDENT)) {
        return new Student(id, username, password, name, email);
    }
    if (role.equals(FACILITIES)) {
        return new FacilitiesOfficer(id, username, password, name, email);
    }
    if (role.equals(ATTENDANCE)) {
        return new AttendanceOfficer(id, username, password, name, email);
    }
    throw new IllegalArgumentException("Unknown role: " + role);
}

public static User fromFileString(String line) {
    // Split the line by "|" into separate pieces
    String[] parts = line.split("\\|", -1);

    String id = parts[0];
    String username = parts[1];
    String password = parts[2];
    String name = parts[3];
    String email = parts[4];
    String role = parts[5];

    // Only Instructor has a 7th piece (specialty). Other roles don't have it.
    String specialty = "";
    if (parts.length > 6) {
        specialty = parts[6];
    }

    return create(role, id, username, password, name, email, specialty);
}

}
