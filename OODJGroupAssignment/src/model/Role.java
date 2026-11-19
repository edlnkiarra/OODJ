package model;
public enum Role {
    MANAGER("Manager"),
    ADMINISTRATOR("Administrator"),
    INSTRUCTOR("Instructor"),
    STUDENT("Student"),
    FACILITIES_OFFICER("Facilities Officer"),
    ATTENDANCE_OFFICER("Attendance Officer");
    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    // Helper untuk mengubah teks dari file .txt atau dropdown kembali menjadi enum Role
    public static Role fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        for (Role r : Role.values()) {
            if (r.name().equalsIgnoreCase(value.trim()) || r.displayName.equalsIgnoreCase(value.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + value);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
