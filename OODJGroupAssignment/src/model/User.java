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

    protected User(String userId, String userUsername, String userPassword, String userName, String userEmail) {
        id = userId;
        username = userUsername;
        password = userPassword;
        name = userName;
        email = userEmail;
    }

    // Abstract method (wajib dibuat di setiap subclass/role)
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

    // Set into text file: id|username|password|name|email|role
    public String toFileString() {
        return String.join("|", id, username, password, name, email, getRole());
    }

    /** Role prefix used for generating IDs later (e.g. STU from STUDENT). */
    public static String idPrefix(String role) { return role.substring(0, 3); }

    /** Factory: creates the correct subclass for the role. */
    public static User create(String role, String id, String username, String password, String name, String email, String specialty) {
        switch (role) {
            case MANAGER:    return new Manager(id, username, password, name, email);
            case ADMIN:      return new Administrator(id, username, password, name, email);
            case INSTRUCTOR: return new Instructor(id, username, password, name, email, specialty);
            case STUDENT:    return new Student(id, username, password, name, email);
            case FACILITIES: return new FacilitiesOfficer(id, username, password, name, email);
            case ATTENDANCE: return new AttendanceOfficer(id, username, password, name, email);
            default: throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    /** Reads one line from the text file and turns it back into a User object. */
    public static User fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        // p[0]=id p[1]=username p[2]=password p[3]=name p[4]=email p[5]=role p[6]=specialty (optional, instructor only)
        return create(p[5], p[0], p[1], p[2], p[3], p[4], p.length > 6 ? p[6] : "");
    }
}