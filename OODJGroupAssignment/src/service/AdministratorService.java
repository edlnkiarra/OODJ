package service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class AdministratorService {
    // paths to the text files (one record per line, separated by |)
    private static final String USERS_FILE = "data/users.txt";
    private static final String PAYMENTS_FILE = "data/payments.txt";
    private static final String BOOKINGS_FILE = "data/bookings.txt";
    private static final String CLASSES_FILE = "data/classes.txt";

    // ================= file helpers =================

    // read all lines from a file (empty list if the file does not exist yet)
    private List<String> readLines(String file){
        try{
            if (!Files.exists(Paths.get(file))){
                return new ArrayList<>();
            }
            return new ArrayList<>(Files.readAllLines(Paths.get(file)));
        } catch (IOException e){
            throw new RuntimeException("Cannot read " + file);
        }
    }

    // override the file with updated lines
    private void writeLines(String file, List<String> lines){
        try{
            Files.write(Paths.get(file), lines);
        } catch (IOException e){
            throw new RuntimeException("Cannot write " + file);
        }
    }

    // =========================================================
    // MANAGE STAFF (instructor, facilities officer, attendance officer)
    // =========================================================

    // convert a line into a Staff object (return null if the role is not managed by the administrator)
    private Staff parseStaff(String line){
        String[] p = line.split("\\|", -1);
        if (p.length < 6){
            return null;
        }
        try{
            String role = p[4];
            double salary = Double.parseDouble(p[5]);
            if (role.equals("INSTRUCTOR")){
                double rating = (p.length > 7 && !p[7].isEmpty()) ? Double.parseDouble(p[7]) : 0.0;
                return new Instructor(p[0], p[1], p[2], p[3], salary, p.length > 6 ? p[6] : "", rating);
            }
            if (role.equals("FACILITIES_OFFICER")){
                return new FacilitiesOfficer(p[0], p[1], p[2], p[3], salary);
            }
            if (role.equals("ATTENDANCE_OFFICER")){
                return new AttendanceOfficer(p[0], p[1], p[2], p[3], salary);
            }
        } catch (NumberFormatException e){
            return null;
        }
        return null;
    }

    // view - read the file and collect all valid staff records
    public List<Staff> getAllStaff(){
        List<Staff> list = new ArrayList<>();
        for (String line : readLines(USERS_FILE)){
            Staff s = parseStaff(line);
            if (s != null){
                list.add(s);
            }
        }
        return list;
    }

    // search - case insensitive match (ID, name, email or specialization), role null = all roles
    public List<Staff> searchStaff(String keyword, Role role){
        String k = keyword.toLowerCase().trim();
        List<Staff> result = new ArrayList<>();
        for (Staff s : getAllStaff()){
            String special = "";
            if (s instanceof Instructor){
                special = ((Instructor) s).getSpecialization().toLowerCase();
            }
            boolean roleMatch = (role == null || s.getRole() == role);
            boolean textMatch = s.getId().toLowerCase().contains(k)
                    || s.getName().toLowerCase().contains(k)
                    || s.getEmail().toLowerCase().contains(k)
                    || special.contains(k);
            if (roleMatch && textMatch){
                result.add(s);
            }
        }
        return result;
    }

    // the first letter of the ID for each role (same as the existing data: I, F, T)
    private String getPrefix(Role role){
        if (role == Role.INSTRUCTOR){
            return "I";
        }
        if (role == Role.FACILITIES_OFFICER){
            return "F";
        }
        if (role == Role.ATTENDANCE_OFFICER){
            return "T";
        }
        if (role == Role.STUDENT){
            return "S";
        }
        throw new IllegalArgumentException("The administrator cannot manage " + role + ".");
    }

    // generate ID (highest number of that letter + 1), for example I006, T006
    private String generateId(String prefix){
        int max = 0;
        for (String line : readLines(USERS_FILE)){
            String id = line.split("\\|", -1)[0];
            if (id.startsWith(prefix) && id.length() > prefix.length()){
                try{
                    int number = Integer.parseInt(id.substring(prefix.length()));
                    if (number > max){
                        max = number;
                    }
                } catch (NumberFormatException e){
                    // not an ID like I001, skip it
                }
            }
        }
        return String.format(prefix + "%03d", max + 1);
    }

    // ** validate input (email must be different from ALL users, because email is the login name)
    private void validate(String name, String email, String password, String ownId){
        if (name.trim().isEmpty()){
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (!email.contains("@") || !email.contains(".")){
            throw new IllegalArgumentException("Email is not valid.");
        }
        if (password.length() < 4){
            throw new IllegalArgumentException("Password must be at least 4 char.");
        }
        if (name.contains("|") || email.contains("|") || password.contains("|")){
            throw new IllegalArgumentException("Character '|' is not allowed.");
        }
        for (String line : readLines(USERS_FILE)){
            String[] p = line.split("\\|");
            if (p.length > 2 && p[2].equalsIgnoreCase(email.trim()) && !p[0].equals(ownId)){
                throw new IllegalArgumentException("Email already in use.");
            }
        }
    }

    // ** validate the staff only fields
    private void validateStaff(Role role, double salary, String specialization){
        if (role != Role.INSTRUCTOR && role != Role.FACILITIES_OFFICER && role != Role.ATTENDANCE_OFFICER){
            throw new IllegalArgumentException("Role must be Instructor, Facilities Officer or Attendance Officer.");
        }
        if (salary <= 0){
            throw new IllegalArgumentException("Salary must be more than 0.");
        }
        if (role == Role.INSTRUCTOR){
            if (specialization.trim().isEmpty()){
                throw new IllegalArgumentException("Specialization cannot be empty.");
            }
            if (specialization.contains("|")){
                throw new IllegalArgumentException("Character '|' is not allowed.");
            }
        }
    }

    // create the right Staff object for the role
    private Staff createStaff(Role role, String id, String name, String email, String password,
                              double salary, String specialization, double rating){
        if (role == Role.INSTRUCTOR){
            return new Instructor(id, name, email, password, salary, specialization.trim(), rating);
        }
        if (role == Role.FACILITIES_OFFICER){
            return new FacilitiesOfficer(id, name, email, password, salary);
        }
        return new AttendanceOfficer(id, name, email, password, salary);
    }

    // add - validate input, generate next ID, append new line, save file
    public void addStaff(Role role, String name, String email, String password, double salary, String specialization){
        validate(name, email, password, "");
        validateStaff(role, salary, specialization);
        Staff staff = createStaff(role, generateId(getPrefix(role)), name.trim(), email.trim(),
                password, salary, specialization, 0.0);
        List<String> lines = readLines(USERS_FILE);
        lines.add(staff.toFileString());
        writeLines(USERS_FILE, lines);
    }

    // ** update - validate input, locate matching ID, replace it (rating is kept), save the file
    public void updateStaff(String id, String name, String email, String password, double salary, String specialization){
        List<String> lines = readLines(USERS_FILE);
        for (int i = 0; i < lines.size(); i++){
            Staff old = parseStaff(lines.get(i));
            if (old != null && old.getId().equals(id)){
                validate(name, email, password, id);
                validateStaff(old.getRole(), salary, specialization);
                double rating = 0.0;
                if (old instanceof Instructor){
                    rating = ((Instructor) old).getAverageRating();
                }
                Staff updated = createStaff(old.getRole(), id, name.trim(), email.trim(), password,
                        salary, specialization, rating);
                lines.set(i, updated.toFileString());
                writeLines(USERS_FILE, lines);
                return;
            }
        }
        throw new IllegalArgumentException("Staff not found.");
    }

    // delete - locate matching ID, remove from list, save file (other roles can not be deleted here)
    public void deleteStaff(String id){
        List<String> lines = readLines(USERS_FILE);
        for (int i = 0; i < lines.size(); i++){
            Staff s = parseStaff(lines.get(i));
            if (s != null && s.getId().equals(id)){
                lines.remove(i);
                writeLines(USERS_FILE, lines);
                return;
            }
        }
        throw new IllegalArgumentException("Staff not found.");
    }

    // how many classes this instructor teaches (used for the delete warning)
    public int countClasses(String instructorId){
        int count = 0;
        for (String line : readLines(CLASSES_FILE)){
            String[] p = line.split("\\|", -1);
            if (p.length > 1 && p[1].equals(instructorId)){
                count++;
            }
        }
        return count;
    }

    // =========================================================
    // MANAGE STUDENT
    // =========================================================

    // convert a line into a Student object (return null if it is not a student)
    private Student parseStudent(String line){
        String[] p = line.split("\\|", -1);
        if (p.length < 6 || !p[4].equals("STUDENT")){
            return null;
        }
        return new Student(p[0], p[1], p[2], p[3], p[5]);
    }

    // view - read the file and collect all student records
    public List<Student> getAllStudents(){
        List<Student> list = new ArrayList<>();
        for (String line : readLines(USERS_FILE)){
            Student s = parseStudent(line);
            if (s != null){
                list.add(s);
            }
        }
        return list;
    }

    // search - case insensitive match (ID, name, email or martial art)
    public List<Student> searchStudents(String keyword){
        String k = keyword.toLowerCase().trim();
        List<Student> result = new ArrayList<>();
        for (Student s : getAllStudents()){
            if (s.getId().toLowerCase().contains(k)
                    || s.getName().toLowerCase().contains(k)
                    || s.getEmail().toLowerCase().contains(k)
                    || s.getMartialArt().toLowerCase().contains(k)){
                result.add(s);
            }
        }
        return result;
    }

    // ** validate the student only field
    private void validateStudent(String martialArt){
        if (martialArt.trim().isEmpty()){
            throw new IllegalArgumentException("Martial art cannot be empty.");
        }
        if (martialArt.contains("|")){
            throw new IllegalArgumentException("Character '|' is not allowed.");
        }
    }

    // add - validate input, generate next ID, append new line, save file
    public void addStudent(String name, String email, String password, String martialArt){
        validate(name, email, password, "");
        validateStudent(martialArt);
        Student student = new Student(generateId("S"), name.trim(), email.trim(), password, martialArt.trim());
        List<String> lines = readLines(USERS_FILE);
        lines.add(student.toFileString());
        writeLines(USERS_FILE, lines);
    }

    // ** update - validate input, locate matching ID, replace it, save the file
    public void updateStudent(String id, String name, String email, String password, String martialArt){
        List<String> lines = readLines(USERS_FILE);
        for (int i = 0; i < lines.size(); i++){
            Student old = parseStudent(lines.get(i));
            if (old != null && old.getId().equals(id)){
                validate(name, email, password, id);
                validateStudent(martialArt);
                Student updated = new Student(id, name.trim(), email.trim(), password, martialArt.trim());
                lines.set(i, updated.toFileString());
                writeLines(USERS_FILE, lines);
                return;
            }
        }
        throw new IllegalArgumentException("Student not found.");
    }

    // delete - locate matching ID, remove from list, save file
    public void deleteStudent(String id){
        List<String> lines = readLines(USERS_FILE);
        for (int i = 0; i < lines.size(); i++){
            Student s = parseStudent(lines.get(i));
            if (s != null && s.getId().equals(id)){
                lines.remove(i);
                writeLines(USERS_FILE, lines);
                return;
            }
        }
        throw new IllegalArgumentException("Student not found.");
    }

    // how many lines of a file have this student ID in the given column (used for the delete warning)
    private int countRows(String file, int column, String studentId){
        int count = 0;
        for (String line : readLines(file)){
            String[] p = line.split("\\|", -1);
            if (p.length > column && p[column].equals(studentId)){
                count++;
            }
        }
        return count;
    }

    public int countBookings(String studentId){
        return countRows(BOOKINGS_FILE, 1, studentId);
    }

    public int countPayments(String studentId){
        return countRows(PAYMENTS_FILE, 2, studentId);
    }

    // =========================================================
    // PAYMENT RECORDS (PaymentID|BookingID|StudentID|Amount|Date|Method)
    // =========================================================

    // convert a line into a Payment object (return null if the line is not valid)
    private Payment parsePayment(String line){
        String[] p = line.split("\\|", -1);
        if (p.length < 6){
            return null;
        }
        try{
            return new Payment(p[0], p[1], p[2], Double.parseDouble(p[3]), p[4], p[5]);
        } catch (NumberFormatException e){
            return null;
        }
    }

    // the payment only has the student ID, so look up the name in users.txt
    public String getStudentName(String studentId){
        for (String line : readLines(USERS_FILE)){
            String[] p = line.split("\\|", -1);
            if (p.length > 1 && p[0].equals(studentId)){
                return p[1];
            }
        }
        return "(removed student)";
    }

    // the payment only has the booking ID, so look up the class: booking -> class -> discipline
    public String getClassName(String bookingId){
        String classId = "";
        for (String line : readLines(BOOKINGS_FILE)){
            String[] p = line.split("\\|", -1);
            if (p.length > 2 && p[0].equals(bookingId)){
                classId = p[2];
            }
        }
        for (String line : readLines(CLASSES_FILE)){
            String[] p = line.split("\\|", -1);
            if (p.length > 2 && p[0].equals(classId)){
                return p[2];
            }
        }
        return "-";
    }

    // the payment methods that really exist in the file (for the filter list)
    public List<String> getPaymentMethods(){
        List<String> methods = new ArrayList<>();
        for (String line : readLines(PAYMENTS_FILE)){
            Payment p = parsePayment(line);
            if (p != null && !methods.contains(p.getMethod())){
                methods.add(p.getMethod());
            }
        }
        return methods;
    }

    // ** convert a typed date (yyyy-MM-dd) into LocalDate, empty text = no date
    private LocalDate parseDate(String text, String label){
        if (text == null || text.trim().isEmpty()){
            return null;
        }
        try{
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e){
            throw new IllegalArgumentException(label + " date must be like 2026-11-30.");
        }
    }

    // ** search - keyword (any ID, student name, class, date, method), method (null = all), date range
    public List<Payment> searchPayments(String keyword, String method, String from, String to){
        String k = keyword.toLowerCase().trim();
        LocalDate fromDate = parseDate(from, "From");
        LocalDate toDate = parseDate(to, "To");
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)){
            throw new IllegalArgumentException("From date must not be after To date.");
        }
        List<Payment> result = new ArrayList<>();
        for (String line : readLines(PAYMENTS_FILE)){
            Payment p = parsePayment(line);
            if (p == null){
                continue;
            }
            String text = (line + " " + getStudentName(p.getId()) + " " + getClassName(p.getBookingId())).toLowerCase();
            boolean keywordMatch = text.contains(k);
            boolean methodMatch = (method == null || p.getMethod().equalsIgnoreCase(method));
            boolean dateMatch = true;
            if (fromDate != null || toDate != null){
                try{
                    LocalDate date = LocalDate.parse(p.getPaymentDate());
                    dateMatch = (fromDate == null || !date.isBefore(fromDate))
                            && (toDate == null || !date.isAfter(toDate));
                } catch (DateTimeParseException e){
                    dateMatch = false;
                }
            }
            if (keywordMatch && methodMatch && dateMatch){
                result.add(p);
            }
        }
        // newest payment first
        result.sort((a, b) -> b.getPaymentDate().compareTo(a.getPaymentDate()));
        return result;
    }

    // sum total amount from payment list
    public double getTotalAmount(List<Payment> list){
        double total = 0;
        for (Payment p : list){
            total += p.getAmount();
        }
        return total;
    }
}