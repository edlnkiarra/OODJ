package service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
    private static final String RATINGS_FILE = "data/ratings.txt";
    private static final String LOG_FILE = "data/admin_activity_log.txt";

    // the administrator who is logged in (set by the dashboard, used by the activity log)
    private Administrator actor;

    // martial arts shown in the drop down lists
    public static final String[] DISCIPLINES = {"Karate", "Judo", "Taekwondo", "MMA", "Muay Thai"};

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

    // override the file with updated lines (write a temp file first, so the data is not lost if it fails)
    private void writeLines(String file, List<String> lines){
        try{
            Path target = Paths.get(file);
            Path temp = Paths.get(file + ".tmp");
            Files.write(temp, lines);
            try{
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e){
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e){
            throw new RuntimeException("Cannot write " + file);
        }
    }

    // find the position of the line with this ID (-1 if there is no such line)
    private int findLine(List<String> lines, String id){
        for (int i = 0; i < lines.size(); i++){
            if (lines.get(i).split("\\|", -1)[0].equals(id)){
                return i;
            }
        }
        return -1;
    }

    // =========================================================
    // VALIDATION (shared by staff and student)
    // =========================================================

    // text must start with a letter, then only letters or the extra characters, and be min..max long
    private boolean isValidText(String text, int min, int max, String extra){
        if (text.length() < min || text.length() > max || !Character.isLetter(text.charAt(0))){
            return false;
        }
        for (int i = 0; i < text.length(); i++){
            char c = text.charAt(i);
            if (!Character.isLetter(c) && extra.indexOf(c) < 0){
                return false;
            }
        }
        return true;
    }

    // simple email check: one @, the name before it, a dot in the domain (not first or last), no space
    private boolean isValidEmail(String email){
        int at = email.indexOf('@');
        if (at < 1 || at != email.lastIndexOf('@') || email.contains(" ")){
            return false;
        }
        String domain = email.substring(at + 1);
        int dot = domain.lastIndexOf('.');
        return dot > 0 && domain.length() - dot - 1 >= 2 && !domain.contains("..");
    }

    // validate the fields every user has. Email must be different from all users (it is the login name).
    // passwordRequired = true for Add, false for Update (empty password = keep the old one)
    private void validate(String name, String email, String password, boolean passwordRequired, String ownId){
        if (name.trim().isEmpty()){
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (!isValidText(name.trim(), 2, 50, " .'/-")){
            throw new IllegalArgumentException("Name must be 2-50 letters (spaces and . ' / - are allowed).");
        }
        if (email.trim().isEmpty()){
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        if (!isValidEmail(email.trim()) || email.length() > 50){
            throw new IllegalArgumentException("Email is not valid (example: name@sda.com).");
        }
        if (passwordRequired || !password.isEmpty()){
            if (password.length() < 4){
                throw new IllegalArgumentException("Password must be at least 4 char.");
            }
            if (password.length() > 30){
                throw new IllegalArgumentException("Password must not be more than 30 char.");
            }
            if (password.contains("|")){
                throw new IllegalArgumentException("Character '|' is not allowed.");
            }
            if (!password.equals(password.trim())){
                throw new IllegalArgumentException("Password must not start or end with a space.");
            }
        }
        for (String line : readLines(USERS_FILE)){
            String[] p = line.split("\\|", -1);
            if (p.length > 2 && p[2].equalsIgnoreCase(email.trim()) && !p[0].equals(ownId)){
                throw new IllegalArgumentException("Email already in use by " + p[0] + ".");
            }
        }
    }

    // validate a martial art / specialization: it must be one of the 5 classes in DISCIPLINES
    private void validateArt(String text, String label){
        if (text.trim().isEmpty()){
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        for (String art : DISCIPLINES){
            if (art.equalsIgnoreCase(text.trim())){
                return;
            }
        }
        throw new IllegalArgumentException(label + " must be one of: Karate, Judo, Taekwondo, MMA, Muay Thai.");
    }

    // the first letter of the ID for each role (same as the existing data: I, F, T, S)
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
        if (role == Role.MANAGER){
            return "M";
        }
        if (role == Role.STUDENT){
            return "S";
        }
        throw new IllegalArgumentException("The administrator cannot manage " + role + ".");
    }

    // generate ID (highest number of that letter + 1), for example I006, T006, S006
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

    // =========================================================
    // MANAGE STAFF (manager, instructor, facilities officer, attendance officer)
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
            if (role.equals("MANAGER")){
                return new Manager(p[0], p[1], p[2], p[3], salary);
            }
            if (role.equals("INSTRUCTOR")){
                return new Instructor(p[0], p[1], p[2], p[3], salary,
                        p.length > 6 ? p[6] : "");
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

    // view: read the file and collect all valid staff records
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

    // search: case insensitive match (ID, name, email or specialization), role null = all roles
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
    
    // Calculate an instructor's average rating using records from ratings.txt
    public double getInstructorAverageRating(String instructorId) {
        double totalRating = 0.0;
        int count = 0;

        for (String line : readLines(RATINGS_FILE)) {
            String[] p = line.split("\\|", -1);

            // Rating format:
            // RatingID|StudentID|InstructorID|ClassID|Score|Comment
            if (p.length >= 5 && p[2].equals(instructorId)) {
                try {
                    totalRating += Double.parseDouble(p[4]);
                    count++;
                } catch (NumberFormatException e) {
                    // Skip invalid rating records
                }
            }
        }
        if (count == 0) {
            return 0.0;
        }
        return totalRating / count;
    }

    // validate the staff only fields
    private void validateStaff(Role role, double salary, String specialization){
        if (role != Role.INSTRUCTOR && role != Role.FACILITIES_OFFICER && role != Role.ATTENDANCE_OFFICER
                && role != Role.MANAGER){
            throw new IllegalArgumentException("Role must be Instructor, Facilities Officer, Attendance Officer or Manager.");
        }
        if (Double.isNaN(salary) || salary <= 0){
            throw new IllegalArgumentException("Salary must be more than 0.");
        }
        if (salary > 100000){
            throw new IllegalArgumentException("Salary must not be more than 100000.");
        }
        if (role == Role.INSTRUCTOR){
            validateArt(specialization, "Specialization");
        }
    }

    // create the right Staff object for the role
    private Staff createStaff(Role role, String id, String name, String email, String password,
                              double salary, String specialization, double rating){
        if (role == Role.INSTRUCTOR){
            return new Instructor(id, name, email, password, salary, specialization.trim());
        }
        if (role == Role.FACILITIES_OFFICER){
            return new FacilitiesOfficer(id, name, email, password, salary);
        }
        if (role == Role.MANAGER){
            return new Manager(id, name, email, password, salary);
        }
        return new AttendanceOfficer(id, name, email, password, salary);
    }

    // add: validate input, generate next ID, append new line, save file
    public void addStaff(Role role, String name, String email, String password, double salary, String specialization){
        validate(name, email, password, true, "");
        validateStaff(role, salary, specialization);
        Staff staff = createStaff(role, generateId(getPrefix(role)), name.trim(), email.trim(),
                password, salary, specialization, 0.0);
        List<String> lines = readLines(USERS_FILE);
        lines.add(staff.toFileString());
        writeLines(USERS_FILE, lines);
        logActivity("ADD", "STAFF", staff.getId() + " - " + staff.getName() + " (" + staff.getRole() + ")");
    }

    // update: validate input, locate matching ID, replace it, save the file
    // (empty password = keep the old password, the instructor rating is also kept)
    public void updateStaff(String id, String name, String email, String password, double salary, String specialization){
        List<String> lines = readLines(USERS_FILE);
        int index = findLine(lines, id);
        Staff old = (index < 0) ? null : parseStaff(lines.get(index));
        if (old == null){
            throw new IllegalArgumentException("Staff not found.");
        }
        validate(name, email, password, false, id);
        validateStaff(old.getRole(), salary, specialization);
        double rating = 0.0;
        String newPassword = password.isEmpty() ? old.getPassword() : password;
        Staff updated = createStaff(old.getRole(), id, name.trim(), email.trim(), newPassword,
                salary, specialization, rating);
        lines.set(index, updated.toFileString());
        writeLines(USERS_FILE, lines);
        logActivity("UPDATE", "STAFF", id + " - " + updated.getName() + (password.isEmpty() ? "" : " (password changed)"));
    }

    // delete: locate matching ID, remove from list, save file (other roles can not be deleted here)
    public void deleteStaff(String id){
        List<String> lines = readLines(USERS_FILE);
        int index = findLine(lines, id);
        Staff staff = (index < 0) ? null : parseStaff(lines.get(index));
        if (staff == null){
            throw new IllegalArgumentException("Staff not found.");
        }
        // the system always needs at least one manager (only a manager can create administrators)
        if (staff.getRole() == Role.MANAGER && countRole(Role.MANAGER) <= 1){
            throw new IllegalArgumentException("The last Manager cannot be deleted.");
        }
        lines.remove(index);
        writeLines(USERS_FILE, lines);
        logActivity("DELETE", "STAFF", id + " - " + staff.getName() + " (" + staff.getRole() + ")");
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
    // MANAGE STUDENTS
    // =========================================================

    // convert a line into a Student object (return null if it is not a student)
    private Student parseStudent(String line){
        String[] p = line.split("\\|", -1);
        if (p.length < 6 || !p[4].equals("STUDENT")){
            return null;
        }
        return new Student(p[0], p[1], p[2], p[3], p[5]);
    }

    // view: read the file and collect all student records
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

    // search: case insensitive match (ID, name, email or martial art)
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

    // add: validate input, generate next ID, append new line, save file
    public void addStudent(String name, String email, String password, String martialArt){
        validate(name, email, password, true, "");
        validateArt(martialArt, "Martial art");
        Student student = new Student(generateId("S"), name.trim(), email.trim(), password, martialArt.trim());
        List<String> lines = readLines(USERS_FILE);
        lines.add(student.toFileString());
        writeLines(USERS_FILE, lines);
        logActivity("ADD", "STUDENT", student.getId() + " - " + student.getName());
    }

    // update: validate input, locate matching ID, replace it, save the file (empty password = keep the old one)
    public void updateStudent(String id, String name, String email, String password, String martialArt){
        List<String> lines = readLines(USERS_FILE);
        int index = findLine(lines, id);
        Student old = (index < 0) ? null : parseStudent(lines.get(index));
        if (old == null){
            throw new IllegalArgumentException("Student not found.");
        }
        validate(name, email, password, false, id);
        validateArt(martialArt, "Martial art");
        String newPassword = password.isEmpty() ? old.getPassword() : password;
        Student updated = new Student(id, name.trim(), email.trim(), newPassword, martialArt.trim());
        lines.set(index, updated.toFileString());
        writeLines(USERS_FILE, lines);
        logActivity("UPDATE", "STUDENT", id + " - " + updated.getName() + (password.isEmpty() ? "" : " (password changed)"));
    }

    // delete: locate matching ID, remove from list, save file
    public void deleteStudent(String id){
        List<String> lines = readLines(USERS_FILE);
        int index = findLine(lines, id);
        Student student = (index < 0) ? null : parseStudent(lines.get(index));
        if (student == null){
            throw new IllegalArgumentException("Student not found.");
        }
        lines.remove(index);
        writeLines(USERS_FILE, lines);
        int cancelled = cancelBookingsOfStudent(id);
        logActivity("DELETE", "STUDENT", id + " - " + student.getName()
                + (cancelled > 0 ? " (" + cancelled + " booking(s) cancelled)" : ""));
    }

    // set every BOOKED booking of this student to CANCELLED so the seats are freed (returns how many)
    private int cancelBookingsOfStudent(String studentId){
        List<String> bookings = readLines(BOOKINGS_FILE);
        int count = 0;
        for (int i = 0; i < bookings.size(); i++){
            String[] p = bookings.get(i).split("\\|", -1);
            if (p.length >= 5 && p[1].equals(studentId) && p[4].equals("BOOKED")){
                p[4] = "CANCELLED";
                bookings.set(i, String.join("|", p));
                count++;
            }
        }
        if (count > 0){
            writeLines(BOOKINGS_FILE, bookings);
        }
        return count;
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

    // convert a typed date (yyyy-MM-dd) into LocalDate, empty text = no date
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

    // search: keyword (any ID, student name, class, date, method), method (null = all), date range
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

    // rows for the table: {paymentId, bookingId, studentId, student name, class, amount, date, method}
    public List<String[]> toPaymentRows(List<Payment> list){
        List<String[]> rows = new ArrayList<>();
        for (Payment p : list){
            rows.add(new String[]{p.getPaymentId(), p.getBookingId(), p.getId(),
                getStudentName(p.getId()), getClassName(p.getBookingId()),
                String.valueOf(p.getAmount()), p.getPaymentDate(), p.getMethod()});
        }
        return rows;
    }

    // sum total amount from payment list
    public double getTotalAmount(List<Payment> list){
        double total = 0;
        for (Payment p : list){
            total += p.getAmount();
        }
        return total;
    }

    // =========================================================
    // ACTIVITY LOG (additional feature)
    // one line per action: time|adminId|adminName|action|target|details
    // =========================================================

    // tell the service which administrator is logged in (the log needs to know who did the action)
    public void setActor(Administrator admin){
        this.actor = admin;
    }

    // remove the characters that would break the text file
    private String clean(String text){
        return text.replace('|', '/').replace('\r', ' ').replace('\n', ' ');
    }

    // write one line at the end of the log file.
    // action = LOGIN, LOGOUT, ADD, UPDATE or DELETE. target = STAFF, STUDENT or - (nothing)
    public void logActivity(String action, String target, String details){
        if (actor == null){
            return;
        }
        try{
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String line = time + "|" + actor.getId() + "|" + clean(actor.getName()) + "|" + action + "|"
                    + target + "|" + clean(details);
            List<String> lines = readLines(LOG_FILE);
            lines.add(line);
            writeLines(LOG_FILE, lines);
        } catch (RuntimeException e){
            // the log must never stop the real action (for example when the file is locked)
            System.out.println("Activity log not saved: " + e.getMessage());
        }
    }

    // search: keyword (time, admin, action, target or details), action (null = all), date range
    // returns rows for the table: {time, adminId, adminName, action, target, details}, newest first
    public List<String[]> searchActivities(String keyword, String action, String from, String to){
        String k = keyword.toLowerCase().trim();
        LocalDate fromDate = parseDate(from, "From");
        LocalDate toDate = parseDate(to, "To");
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)){
            throw new IllegalArgumentException("From date must not be after To date.");
        }
        List<String> lines = readLines(LOG_FILE);
        List<String[]> rows = new ArrayList<>();
        // the file is oldest first, so read it from the end to get the newest first
        for (int i = lines.size() - 1; i >= 0; i--){
            String[] p = lines.get(i).split("\\|", -1);
            if (p.length < 6){
                continue;
            }
            boolean keywordMatch = lines.get(i).toLowerCase().contains(k);
            boolean actionMatch = (action == null || p[3].equalsIgnoreCase(action));
            boolean dateMatch = true;
            if (fromDate != null || toDate != null){
                try{
                    LocalDate date = LocalDate.parse(p[0].substring(0, 10));
                    dateMatch = (fromDate == null || !date.isBefore(fromDate))
                            && (toDate == null || !date.isAfter(toDate));
                } catch (RuntimeException e){
                    dateMatch = false;
                }
            }
            if (keywordMatch && actionMatch && dateMatch){
                rows.add(new String[]{p[0], p[1], p[2], p[3], p[4], p[5]});
            }
        }
        return rows;
    }
    
    // Delete one selected activity log record
    public void deleteActivity(String time, String adminId, String adminName,
                               String action, String target, String details) {

        List<String> lines = readLines(LOG_FILE);

        String targetLine = time + "|" + adminId + "|" + adminName + "|"
                + action + "|" + target + "|" + details;

        boolean removed = lines.remove(targetLine);

        if (!removed) {
            throw new IllegalArgumentException("Activity log record not found.");
        }

        writeLines(LOG_FILE, lines);
    }

    // Delete all activity log records
    public void clearAllActivities() {
        writeLines(LOG_FILE, new ArrayList<>());
    }

    // =========================================================
    // OVERVIEW AND ACCOUNT
    // =========================================================

    // count the staff of one role
    public int countRole(Role role){
        return searchStaff("", role).size();
    }
}