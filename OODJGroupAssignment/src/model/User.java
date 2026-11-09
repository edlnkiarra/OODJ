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

}