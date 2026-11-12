package service;

import java.util.ArrayList;
import model.*;
import util.FileHandler;

public class AuthService {

    // Return User kalau  login benar, null kalau salah
    public User login(String username, String password) {
        ArrayList<String> lines = FileHandler.readFile("data/users.txt");

        for (String line : lines) {
            String[] p = line.split("\\|");

            if (p[2].equals(username) && p[3].equals(password)) {
                String role = p[6];

                if (role.equals("Manager")) {
    return new Manager(p[0], p[1], p[2], p[3], p[4]);
} else if (role.equals("Administrator")) {
    return new Administrator(p[0], p[1], p[2], p[3], p[4]);
} else if (role.equals("Instructor")) {
    return new Instructor(p[0], p[1], p[2], p[3], p[4], p[5]);
} else if (role.equals("Student")) {
    return new Student(p[0], p[1], p[2], p[3], p[4]);
} else if (role.equals("Facilities Officer")) {
    return new FacilitiesOfficer(p[0], p[1], p[2], p[3], p[4]);
} else if (role.equals("Attendance Officer")) {
    return new AttendanceOfficer(p[0], p[1], p[2], p[3], p[4]);
}
            }
        }
        return null;
    }
}
