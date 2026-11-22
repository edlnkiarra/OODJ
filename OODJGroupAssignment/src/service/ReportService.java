//GANTI
package service;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class ReportService {
    private static final String USERS_FILE = "data/users.txt";
    private static final String PAYMENTS_FILE = "data/payments.txt";

    private List<String> readLines(String file) {
        try {
            return Files.readAllLines(Paths.get(file));
        } catch (IOException e) {
            throw new RuntimeException("Cannot read " + file);
        }
    }

        // Convert one line into Administrator / Instructor / FacilitiesOfficer (null for other roles)
    private Staff parseStaff(String line) {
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
        return null;   // Manager, Student, Attendance Officer tidak masuk Staff Report
    }

    // STAFF REPORT: role = null means all roles, name can be empty
    public List<Staff> getStaffReport(Role role, String name) {
        String k = name.toLowerCase().trim();
        List<Staff> result = new ArrayList<>();
        for (String line : readLines(USERS_FILE)) {
            Staff s = parseStaff(line);
            if (s == null) {
                continue;
            }
            boolean roleMatch = (role == null || s.getRole() == role);
            boolean nameMatch = s.getName().toLowerCase().contains(k);
            if (roleMatch && nameMatch) {
                result.add(s);
            }
        }
        return result;
    }

    // Total of one role inside a list
    public int countRole(List<Staff> list, Role role) {
        int count = 0;
        for (Staff s : list) {
            if (s.getRole() == role) {
                count++;
            }
        }
        return count;
    }

    // REVENUE REPORT. File format: PaymentID|BookingID|StudentID|Amount|Date|Method
    public List<Payment> getRevenueReport(String keyword) {
        String k = keyword.toLowerCase().trim();
        List<Payment> result = new ArrayList<>();
        for (String line : readLines(PAYMENTS_FILE)) {
            String[] p = line.split("\\|");
            if (p.length < 6) {
                continue;
            }
            Payment pay = new Payment(p[0], p[1], p[2], Double.parseDouble(p[3]), p[4], p[5]);
            if (line.toLowerCase().contains(k)) {
                result.add(pay);
            }
        }
        return result;
    }

    public double getTotalRevenue(List<Payment> list) {
        double total = 0;
        for (Payment p : list) {
            total += p.getAmount();
        }
        return total;
    }
}

