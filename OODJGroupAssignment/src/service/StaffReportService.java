package service;

import java.util.List;
import java.nio.file.*;
import java.io.IOException;
import java.util.ArrayList;
import model.*;

// staff report generation from user.txt
public class StaffReportService {
    public static final String USERS_FILE = "data/users.txt";
    
    // read all lines from the file
    private List<String> readLines(String file){
        try{
            return Files.readAllLines(Paths.get(file));
        } catch (IOException e){
           throw new RuntimeException("Cannot read "+file);
        }
    }
    
    // parse line into Staff subclass, return null for non-staff or invalid row
    private Staff parseStaff(String line){
        String[] p = line.split("\\|");
        if (p.length < 6) {
            return null;
        }
        String role = p[4];

        if (role.equals("ADMINISTRATOR")) {
            return new Administrator(p[0], p[1], p[2], p[3], Double.parseDouble(p[5]));
        }
        if (role.equals("INSTRUCTOR")) {
            return new Instructor(p[0], p[1], p[2], p[3], Double.parseDouble(p[5]),
                    p[6], Double.parseDouble(p[7]));
        }
        if (role.equals("FACILITIES_OFFICER")) {
            return new FacilitiesOfficer(p[0], p[1], p[2], p[3], Double.parseDouble(p[5]));
        }
        if (role.equals("MANAGER")) {
            return new Manager(p[0], p[1], p[2], p[3], Double.parseDouble(p[5]));
        }
        if (role.equals("ATTENDANCE_OFFICER")) {
            return new AttendanceOfficer(p[0], p[1], p[2], p[3], Double.parseDouble(p[5]));
        }
        return null;
    }
    
    // ** filter staff by role (null = all) and name keyword
    public List<Staff> getStaffReport(Role role, String name){
        String k = name.toLowerCase().trim();
        List<Staff> result = new ArrayList<>();
        for (String line : readLines(USERS_FILE)) {
            Staff s = parseStaff(line);
            if (s == null) {
                continue;
            }
            boolean roleMatch = (role == null || s.getRole() == role);
            boolean idMatch = s.getId().toLowerCase().contains(k);
            boolean nameMatch = s.getName().toLowerCase().contains(k);
            if (roleMatch && (idMatch||nameMatch)){
                result.add(s);
            }
        }
        return result;
    }
    
    // count matching role in the list
    public int countRole(List<Staff> list, Role role){
        int count =0;
        for (Staff s : list){
            if(s.getRole() == role){
                count++;
            }
        }
        return count;
    }
    
}


