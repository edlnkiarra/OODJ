package service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import model.Attendance;
import model.Booking;

public class AttendanceService {

    private static final String FILE = "data/attendance.txt";

    // Create data folder and attendance file
    private void initializeFile() {
        try {
            Path folder = Paths.get("data");

            if (!Files.exists(folder)) {
                Files.createDirectories(folder);
            }

            Path file = Paths.get(FILE);

            if (!Files.exists(file)) {
                Files.createFile(file);
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Cannot initialize attendance file.", e);
        }
    }

    // Read all attendance records
    public List<Attendance> getAllAttendance() {

        initializeFile();

        List<Attendance> records = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(
                Paths.get(FILE));

            for (String line : lines) {

                String[] data = line.split("\\|", -1);

                if (data.length == 5) {

                    Attendance attendance = new Attendance(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4]
                    );

                    records.add(attendance);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Cannot read attendance records.", e);
        }

        return records;
    }

    // Record new student attendance
    public boolean recordAttendance(
        String attendanceId,
        String classId,
        String studentId,
        String date,
        String status) {

        initializeFile();

        if (attendanceId == null || attendanceId.trim().isEmpty()
                || classId == null || classId.trim().isEmpty()
                || studentId == null || studentId.trim().isEmpty()
                || !isValidDate(date)
                || !isValidStatus(status)) {
            return false;
        }

        attendanceId = attendanceId.trim();
        classId = classId.trim();
        studentId = studentId.trim();
        date = date.trim();
        status = status.trim();

        // Check whether student exists
        if (!studentExists(studentId)) {
            return false;
        }

        // Check whether class exists
        if (!classExists(classId)) {
            return false;
        }

        // Check whether student has an active booking
        if (!hasActiveBooking(classId, studentId)) {
            return false;
        }

        List<Attendance> records = getAllAttendance();

        // Prevent duplicate attendance
        for (Attendance a : records) {

            if (a.getClassId().equalsIgnoreCase(classId)
                    && a.getId().equalsIgnoreCase(studentId)
                    && a.getDate().equals(date)) {
                return false;
            }

            if (a.getAttendanceId().equalsIgnoreCase(attendanceId)) {
                return false;
            }
        }

        Attendance attendance = new Attendance(
            attendanceId,
            classId,
            studentId,
            date,
            status
        );

        try {
            Files.write(
                Paths.get(FILE),
                (attendance.toFileString()
                    + System.lineSeparator()).getBytes(),
                StandardOpenOption.APPEND
            );

            return true;

        } catch (IOException e) {
            throw new RuntimeException(
                "Cannot save attendance.", e);
        }
    }


    // Update existing attendance status
    public boolean updateAttendance(
            String attendanceId, String newStatus) {

        if (attendanceId == null || attendanceId.trim().isEmpty()
                || !isValidStatus(newStatus)) {
            return false;
        }

        List<Attendance> records = getAllAttendance();

        boolean found = false;

        for (Attendance a : records) {

            if (a.getAttendanceId().equalsIgnoreCase(attendanceId.trim())) {

                a.setStatus(newStatus);
                found = true;
                break;
            }
        }

        if (!found) {
            return false;
        }

        saveAllAttendance(records);

        return true;
    }

    // Search attendance by student ID
    public List<Attendance> searchByStudent(String studentId) {

        List<Attendance> result = new ArrayList<>();

        for (Attendance a : getAllAttendance()) {

            if (a.getId().equalsIgnoreCase(studentId)) {
                result.add(a);
            }
        }

        return result;
    }

    // Search attendance by class ID
    public List<Attendance> searchByClass(String classId) {

        List<Attendance> result = new ArrayList<>();

        for (Attendance a : getAllAttendance()) {

            if (a.getClassId().equalsIgnoreCase(classId)) {
                result.add(a);
            }
        }

        return result;
    }

    // Search attendance by date
    public List<Attendance> searchByDate(String date) {

        List<Attendance> result = new ArrayList<>();

        for (Attendance a : getAllAttendance()) {

            if (a.getDate().equals(date)) {
                result.add(a);
            }
        }

        return result;
    }

    // Count attendance by status
    public int countByStatus(String classId, String date,
                             String status) {

        int count = 0;

        for (Attendance a : getAllAttendance()) {

            if (a.getClassId().equalsIgnoreCase(classId)
                    && a.getDate().equals(date)
                    && a.getStatus().equalsIgnoreCase(status)) {

                count++;
            }
        }

        return count;
    }
    
    // Count attendance by student and status
    public int countByStudentStatus(String studentId, String status) {

        int count = 0;

        for (Attendance a : getAllAttendance()) {
            if (a.getId().equalsIgnoreCase(studentId)
                    && a.getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }

        return count;
    }

    // Count attendance by class and status
    public int countByClassStatus(String classId, String status) {

        int count = 0;

        for (Attendance a : getAllAttendance()) {
            if (a.getClassId().equalsIgnoreCase(classId)
                    && a.getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }

        return count;
    }
    
    // Count attendance by date and status
    public int countByDateStatus(String date, String status) {

        int count = 0;

        for (Attendance a : getAllAttendance()) {

            if (a.getDate().equals(date)
                    && a.getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }

        return count;
    }

    // Calculate attendance percentage by date
    public double getDateAttendancePercentage(String date) {

        int present = countByDateStatus(date, "Present");
        int late = countByDateStatus(date, "Late");
        int absent = countByDateStatus(date, "Absent");

        int total = present + late + absent;

        if (total == 0) {
            return 0;
        }

        return ((present + late) * 100.0) / total;
    }

    // Calculate attendance percentage by class and date
    public double getAttendancePercentage(String classId, String date) {

        int present = countByStatus(classId, date, "Present");
        int late = countByStatus(classId, date, "Late");
        int absent = countByStatus(classId, date, "Absent");

        int total = present + late + absent;

        if (total == 0) {
            return 0;
        }

        return ((present + late) * 100.0) / total;
    }
    
    // Calculate attendance percentage by student
    public double getStudentAttendancePercentage(String studentId) {

        int present = countByStudentStatus(studentId, "Present");
        int late = countByStudentStatus(studentId, "Late");
        int absent = countByStudentStatus(studentId, "Absent");

        int total = present + late + absent;

        if (total == 0) {
            return 0;
        }

        return ((present + late) * 100.0) / total;
    }

    // Calculate attendance percentage by class
    public double getClassAttendancePercentage(String classId) {

        int present = countByClassStatus(classId, "Present");
        int late = countByClassStatus(classId, "Late");
        int absent = countByClassStatus(classId, "Absent");

        int total = present + late + absent;

        if (total == 0) {
            return 0;
        }

        return ((present + late) * 100.0) / total;
    }

    // Save updated attendance records
    private void saveAllAttendance(List<Attendance> records) {

        try {

            List<String> lines = new ArrayList<>();

            for (Attendance a : records) {
                lines.add(a.toFileString());
            }

            Files.write(
                Paths.get(FILE),
                lines
            );

        } catch (IOException e) {
            throw new RuntimeException(
                "Cannot update attendance records.", e);
        }
    }

    // Validate date format yyyy-MM-dd
    private boolean isValidDate(String date) {

        try {
            LocalDate parsedDate = LocalDate.parse(date);

            return parsedDate.toString().equals(date);

        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }

    // Validate attendance status
    private boolean isValidStatus(String status) {

        if (status == null) {
            return false;
        }

        return status.equalsIgnoreCase("Present")
                || status.equalsIgnoreCase("Absent")
                || status.equalsIgnoreCase("Late");
    }
    
    // Check whether student exists
    private boolean studentExists(String studentId) {

        Path file = Paths.get("data/users.txt");

        if (!Files.exists(file)) {
            return false;
        }

        try {
            List<String> lines = Files.readAllLines(file);

            for (String line : lines) {

                String[] data = line.split("\\|", -1);

                if (data.length >= 5
                        && data[0].equalsIgnoreCase(studentId)
                        && data[4].equalsIgnoreCase("STUDENT")) {
                    return true;
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Cannot read user records.", e);
        }

        return false;
    }

    // Check whether class exists
    private boolean classExists(String classId) {

        Path file = Paths.get("data/classes.txt");

        if (!Files.exists(file)) {
            return false;
        }

        try {
            List<String> lines = Files.readAllLines(file);

            for (String line : lines) {

                String[] data = line.split("\\|", -1);

                if (data.length >= 7
                        && data[0].equalsIgnoreCase(classId)) {
                    return true;
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Cannot read class records.", e);
        }

        return false;
    }   

    // Check whether student has an active booking
    private boolean hasActiveBooking(
            String classId, String studentId) {

        for (Booking b : getRegisteredStudents(classId)) {

            if (b.getId().equalsIgnoreCase(studentId)) {
                return true;
            }
        }

        return false;
    }

    // View students registered for a class
    public List<Booking> getRegisteredStudents(String classId) {

        List<Booking> registeredStudents = new ArrayList<>();

        Path bookingFile = Paths.get("data/bookings.txt");

        if (!Files.exists(bookingFile)) {
            return registeredStudents;
        }

        try {
            List<String> lines = Files.readAllLines(bookingFile);

            for (String line : lines) {

                String[] data = line.split("\\|", -1);

                if (data.length == 5
                        && data[2].equalsIgnoreCase(classId)
                        && data[4].equalsIgnoreCase("BOOKED")) {

                    registeredStudents.add(new Booking(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4]
                    ));
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Cannot read booking records.", e);
        }

        return registeredStudents;
    }
    // Generate the next Attendance ID
    private String generateAttendanceId() {

        int max = 0;

        for (Attendance a : getAllAttendance()) {

            String id = a.getAttendanceId();

            if (id.startsWith("AT")) {
                try {
                    int number = Integer.parseInt(id.substring(2));

                    if (number > max) {
                        max = number;
                    }
                } catch (NumberFormatException e) {
                    // Ignore invalid Attendance ID
                }
            }
        }

    return String.format("AT%03d", max + 1);
    }

    // Record attendance for a registered student
    public boolean recordBookedStudentAttendance(
        String classId, String studentId, String date, String status) {

        boolean registered = false;

        for (Booking b : getRegisteredStudents(classId)) {

            if (b.getId().equalsIgnoreCase(studentId)) {
                registered = true;
                break;
            }
        }

        if (!registered) {
            return false;
        }

        String attendanceId = generateAttendanceId();

        return recordAttendance(
            attendanceId,
            classId,
            studentId,
            date,
            status
        );
    }
    // Search attendance by Instructor ID
    public List<Attendance> searchByInstructor(String instructorId) {

        Set<String> classIds = new HashSet<>();

        try {
            Path file = Paths.get("data/classes.txt");

            if (!Files.exists(file)) {
                return new ArrayList<>();
            }

            List<String> lines = Files.readAllLines(file);

            for (String line : lines) {

                String[] data = line.split("\\|", -1);

                if (data.length >= 7
                        && data[1].equalsIgnoreCase(instructorId)) {

                    classIds.add(data[0]);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot read class records.", e);
        }

        List<Attendance> result = new ArrayList<>();

        for (Attendance a : getAllAttendance()) {
            if (classIds.contains(a.getClassId())) {
                result.add(a);
            }
        }

            return result;
    }

    // Search attendance by Discipline
    public List<Attendance> searchByDiscipline(String discipline) {

        Set<String> classIds = new HashSet<>();

        try {
            Path file = Paths.get("data/classes.txt");

            if (!Files.exists(file)) {
                return new ArrayList<>();
            }

            List<String> lines = Files.readAllLines(file);

            for (String line : lines) {

                String[] data = line.split("\\|", -1);

                if (data.length >= 7
                        && data[2].equalsIgnoreCase(discipline)) {

                    classIds.add(data[0]);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot read class records.", e);
        }

        List<Attendance> result = new ArrayList<>();

        for (Attendance a : getAllAttendance()) {
            if (classIds.contains(a.getClassId())) {
                result.add(a);
            }
        }

        return result;
    }
    // Get user name using User ID
    public String getUserName(String userId) {

        Path file = Paths.get("data/users.txt");

        if (!Files.exists(file)) {
            return userId;
        }

        try {
            List<String> lines = Files.readAllLines(file);

            for (String line : lines) {
                String[] data = line.split("\\|", -1);

                if (data.length >= 2
                        && data[0].equalsIgnoreCase(userId)) {
                    return data[1];
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot read user records.", e);
        }

        return userId;
    }

    // Get instructor ID from Class ID
    public String getInstructorId(String classId) {

        Path file = Paths.get("data/classes.txt");

        if (!Files.exists(file)) {
            return "-";
        }

        try {
            List<String> lines = Files.readAllLines(file);

            for (String line : lines) {
                String[] data = line.split("\\|", -1);

                if (data.length >= 7
                        && data[0].equalsIgnoreCase(classId)) {
                    return data[1];
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot read class records.", e);
        }

        return "-";
    }

    // Get discipline from Class ID
    public String getDiscipline(String classId) {

        Path file = Paths.get("data/classes.txt");

        if (!Files.exists(file)) {
            return "-";
        }

        try {
            List<String> lines = Files.readAllLines(file);

            for (String line : lines) {
                String[] data = line.split("\\|", -1);
            
                if (data.length >= 7
                        && data[0].equalsIgnoreCase(classId)) {
                    return data[2];
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Cannot read class records.", e);
        }

        return "-";
    }
}
