package service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class StudentService{
    // paths to the text files (one record per line, separated by |)
    private static final String CLASSES_FILE = "data/classes.txt";
    private static final String BOOKINGS_FILE = "data/bookings.txt";
    private static final String PAYMENTS_FILE = "data/payments.txt";
    private static final String RATINGS_FILE = "data/ratings.txt";
    private static final String ATTENDANCE_FILE = "data/attendance.txt";
    private static final String USERS_FILE = "data/users.txt";
    private static final String SEEN_FILE = "data/seen_cancellations.txt";   // studentId|bookingId

    // status words used in the files (change here if the group uses other words)
    private static final String BOOKED = "BOOKED";
    private static final String CANCELLED = "CANCELLED";
    private static final String PRESENT = "PRESENT";

    // the student who is logged in
    private Student student;

    public StudentService(Student student){
        this.student = student;
    }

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

    // add one new line at the end of the file
    private void appendLine(String file, String newLine){
        List<String> lines = readLines(file);
        lines.add(newLine);
        writeLines(file, lines);
    }

    // generate ID (highest number + 1), for example B001, B002...
    private String generateId(String prefix, String file){
        int max = 0;
        for (String line : readLines(file)){
            String[] p = line.split("\\|");
            if (p[0].startsWith(prefix) && p[0].length() > prefix.length()){
                int number = Integer.parseInt(p[0].substring(prefix.length()));
                if (number > max){
                    max = number;
                }
            }
        }
        return String.format(prefix + "%03d", max + 1);
    }

    // ================= convert lines into objects =================

    private TrainingClass parseClass(String line){
        String[] p = line.split("\\|");
        if (p.length < 7){
            return null;
        }
        return new TrainingClass(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]), Double.parseDouble(p[5]), p[6]);
    }

    private Booking parseBooking(String line){
        String[] p = line.split("\\|");
        if (p.length < 5){
            return null;
        }
        return new Booking(p[0], p[1], p[2], p[3], p[4]);
    }

    private Payment parsePayment(String line){
        String[] p = line.split("\\|");
        if (p.length < 6){
            return null;
        }
        return new Payment(p[0], p[1], p[2], Double.parseDouble(p[3]), p[4], p[5]);
    }

    private Rating parseRating(String line){
        String[] p = line.split("\\|", -1);   // -1 so an empty comment is still kept
        if (p.length < 6){
            return null;
        }
        return new Rating(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]), p[5]);
    }

    private Attendance parseAttendance(String line){
        String[] p = line.split("\\|");
        if (p.length < 5){
            return null;
        }
        return new Attendance(p[0], p[1], p[2], p[3], p[4]);
    }

    // read each file and collect the valid records
    private List<TrainingClass> loadClasses(){
        List<TrainingClass> list = new ArrayList<>();
        for (String line : readLines(CLASSES_FILE)){
            TrainingClass c = parseClass(line);
            if (c != null){
                list.add(c);
            }
        }
        return list;
    }

    private List<Booking> loadBookings(){
        List<Booking> list = new ArrayList<>();
        for (String line : readLines(BOOKINGS_FILE)){
            Booking b = parseBooking(line);
            if (b != null){
                list.add(b);
            }
        }
        return list;
    }

    private List<Payment> loadPayments(){
        List<Payment> list = new ArrayList<>();
        for (String line : readLines(PAYMENTS_FILE)){
            Payment p = parsePayment(line);
            if (p != null){
                list.add(p);
            }
        }
        return list;
    }

    private List<Rating> loadRatings(){
        List<Rating> list = new ArrayList<>();
        for (String line : readLines(RATINGS_FILE)){
            Rating r = parseRating(line);
            if (r != null){
                list.add(r);
            }
        }
        return list;
    }

    private List<Attendance> loadAttendance(){
        List<Attendance> list = new ArrayList<>();
        for (String line : readLines(ATTENDANCE_FILE)){
            Attendance a = parseAttendance(line);
            if (a != null){
                list.add(a);
            }
        }
        return list;
    }

    // ================= classes =================

    // view - all classes that are not cancelled
    public List<TrainingClass> getAllClasses(){
        List<TrainingClass> list = new ArrayList<>();
        for (TrainingClass c : loadClasses()){
            if (!c.getStatus().equalsIgnoreCase(CANCELLED)){
                list.add(c);
            }
        }
        return list;
    }

    // find one class by ID (return null if not found)
    public TrainingClass findClass(String classId){
        for (TrainingClass c : loadClasses()){
            if (c.getClassId().equals(classId)){
                return c;
            }
        }
        return null;
    }

    // the class only has the instructor ID, so look up the name in users.txt
    public String getInstructorName(String instructorId){
        for (String line : readLines(USERS_FILE)){
            String[] p = line.split("\\|");
            if (p.length > 1 && p[0].equals(instructorId)){
                return p[1];
            }
        }
        return instructorId;
    }

    // how many seats are still free (capacity - active bookings)
    public int seatsLeft(TrainingClass c){
        int taken = 0;
        for (Booking b : loadBookings()){
            if (b.getClassId().equals(c.getClassId()) && b.getStatus().equals(BOOKED)){
                taken++;
            }
        }
        return c.getCapacity() - taken;
    }

    // search - case insensitive match (discipline, instructor name, or schedule)
    public List<TrainingClass> searchClasses(String keyword){
        String k = keyword.toLowerCase().trim();
        List<TrainingClass> result = new ArrayList<>();
        for (TrainingClass c : getAllClasses()){
            if (c.getDiscipline().toLowerCase().contains(k)
                    || getInstructorName(c.getId()).toLowerCase().contains(k)
                    || c.getSchedule().toLowerCase().contains(k)){
                result.add(c);
            }
        }
        return result;
    }

    // ================= bookings =================

    // view - active (not cancelled) bookings of this student
    public List<Booking> getMyBookings(){
        List<Booking> list = new ArrayList<>();
        for (Booking b : loadBookings()){
            if (b.getId().equals(student.getId()) && b.getStatus().equals(BOOKED)){
                list.add(b);
            }
        }
        return list;
    }

    // ** validate - class must exist, not booked before, and not full
    private void checkCanBook(String classId){
        TrainingClass c = findClass(classId);
        if (c == null || c.getStatus().equalsIgnoreCase(CANCELLED)){
            throw new IllegalArgumentException("Class is not available.");
        }
        for (Booking b : getMyBookings()){
            if (b.getClassId().equals(classId)){
                throw new IllegalArgumentException("You already booked this class.");
            }
        }
        if (seatsLeft(c) <= 0){
            throw new IllegalArgumentException("This class is full.");
        }
    }

    // book - validate, generate next ID, append new line, save file
    public void bookClass(String classId){
        checkCanBook(classId);
        Booking booking = new Booking(generateId("B", BOOKINGS_FILE), student.getId(),
                classId, LocalDate.now().toString(), BOOKED);
        appendLine(BOOKINGS_FILE, booking.toFileString());
    }

    // override the bookings file with the updated list
    private void saveBookings(List<Booking> bookings){
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings){
            lines.add(b.toFileString());
        }
        writeLines(BOOKINGS_FILE, lines);
    }

    // reschedule - validate new class, locate booking, change its class, save the file
    public void rescheduleBooking(String bookingId, String newClassId){
        checkCanBook(newClassId);
        List<Booking> bookings = loadBookings();
        for (Booking b : bookings){
            if (b.getBookingId().equals(bookingId) && b.getId().equals(student.getId())
                    && b.getStatus().equals(BOOKED)){
                // a paid booking keeps its payment, so it may only move to a class with the same fee
                TrainingClass oldClass = findClass(b.getClassId());
                if (isPaid(bookingId) && (oldClass == null
                        || Double.compare(oldClass.getFee(), findClass(newClassId).getFee()) != 0)){
                    throw new IllegalArgumentException("This booking is already paid, so it can only be moved to a class with the same fee.");
                }
                b.setClassId(newClassId);
                saveBookings(bookings);
                return;
            }
        }
        throw new IllegalArgumentException("Booking not found.");
    }

    // cancel - locate booking, change status to CANCELLED, save the file
    public void cancelBooking(String bookingId){
        List<Booking> bookings = loadBookings();
        for (Booking b : bookings){
            if (b.getBookingId().equals(bookingId) && b.getId().equals(student.getId())
                    && b.getStatus().equals(BOOKED)){
                b.setStatus(CANCELLED);
                saveBookings(bookings);
                return;
            }
        }
        throw new IllegalArgumentException("Booking not found.");
    }

    // ================= payments =================

    // a booking is paid if a payment with its booking ID exists
    public boolean isPaid(String bookingId){
        for (Payment p : loadPayments()){
            if (p.getBookingId().equals(bookingId)){
                return true;
            }
        }
        return false;
    }

    // view - bookings of this student that are not paid yet
    public List<Booking> getUnpaidBookings(){
        List<Booking> list = new ArrayList<>();
        for (Booking b : getMyBookings()){
            if (!isPaid(b.getBookingId())){
                list.add(b);
            }
        }
        return list;
    }

    // add - find unpaid booking, take the fee from the class, append new payment
    public void makePayment(String bookingId, String method){
        for (Booking b : getUnpaidBookings()){
            if (b.getBookingId().equals(bookingId)){
                TrainingClass c = findClass(b.getClassId());
                if (c == null){
                    throw new IllegalArgumentException("Class no longer exists.");
                }
                Payment payment = new Payment(generateId("P", PAYMENTS_FILE), bookingId,
                        student.getId(), c.getFee(), LocalDate.now().toString(), method);
                appendLine(PAYMENTS_FILE, payment.toFileString());
                return;
            }
        }
        throw new IllegalArgumentException("Booking not found or already paid.");
    }

    // search - past payments of this student (ID, booking ID, date, or method)
    public List<Payment> searchPayments(String keyword){
        String k = keyword.toLowerCase().trim();
        List<Payment> result = new ArrayList<>();
        for (Payment p : loadPayments()){
            if (p.getId().equals(student.getId())
                    && (p.getPaymentId().toLowerCase().contains(k)
                    || p.getBookingId().toLowerCase().contains(k)
                    || p.getPaymentDate().toLowerCase().contains(k)
                    || p.getMethod().toLowerCase().contains(k))){
                result.add(p);
            }
        }
        return result;
    }

    // ================= instructor rating =================

    // check if this student already rated the class
    private boolean hasRated(String classId){
        for (Rating r : loadRatings()){
            if (r.getStudentId().equals(student.getId()) && r.getClassId().equals(classId)){
                return true;
            }
        }
        return false;
    }

    // check if a class is already in the list (to avoid duplicates)
    private boolean listHasClass(List<TrainingClass> list, String classId){
        for (TrainingClass c : list){
            if (c.getClassId().equals(classId)){
                return true;
            }
        }
        return false;
    }

    // view - classes this student attended (PRESENT) and has not rated yet
    public List<TrainingClass> getRateableClasses(){
        List<TrainingClass> list = new ArrayList<>();
        for (Attendance a : loadAttendance()){
            if (a.getId().equals(student.getId()) && a.getStatus().equalsIgnoreCase(PRESENT)
                    && !hasRated(a.getClassId())){
                TrainingClass c = findClass(a.getClassId());
                if (c != null && !listHasClass(list, c.getClassId())){
                    list.add(c);
                }
            }
        }
        return list;
    }

    // add - validate (must have attended, only once), generate ID, append new line
    public void addRating(String classId, int score, String comment){
        if (score < 1 || score > 5){
            throw new IllegalArgumentException("Score must be between 1 and 5.");
        }
        if (comment.contains("|")){
            throw new IllegalArgumentException("Character '|' is not allowed.");
        }
        for (TrainingClass c : getRateableClasses()){
            if (c.getClassId().equals(classId)){
                Rating rating = new Rating(generateId("R", RATINGS_FILE), student.getId(),
                        c.getId(), classId, score, comment.trim());
                appendLine(RATINGS_FILE, rating.toFileString());
                return;
            }
        }
        throw new IllegalArgumentException("You can only rate a class you attended, once.");
    }

    // view - one row per instructor: {name, average score, number of ratings}
    public List<String[]> getInstructorRatingSummary(){
        List<Rating> ratings = loadRatings();

        // collect each instructor ID once
        List<String> instructorIds = new ArrayList<>();
        for (Rating r : ratings){
            if (!instructorIds.contains(r.getInstructorId())){
                instructorIds.add(r.getInstructorId());
            }
        }

        // add up the scores of each instructor
        List<String[]> rows = new ArrayList<>();
        for (String instructorId : instructorIds){
            int total = 0;
            int count = 0;
            for (Rating r : ratings){
                if (r.getInstructorId().equals(instructorId)){
                    total += r.getScore();
                    count++;
                }
            }
            double average = (double) total / count;
            rows.add(new String[]{getInstructorName(instructorId),
                String.format("%.1f", average), String.valueOf(count)});
        }
        return rows;
    }
    
    // ================= class cancelled by the instructor =================

    // bookings of this student that were cancelled because the instructor cancelled the class
    public List<Booking> getBookingsCancelledByInstructor(){
        List<Booking> list = new ArrayList<>();
        for (Booking b : loadBookings()){
            if (b.getId().equals(student.getId()) && b.getStatus().equals(CANCELLED)){
                TrainingClass c = findClass(b.getClassId());
                if (c != null && c.getStatus().equalsIgnoreCase(CANCELLED)){
                    list.add(b);
                }
            }
        }
        return list;
    }

    // check if the student was already told about this booking
    private boolean isSeen(String bookingId){
        for (String line : readLines(SEEN_FILE)){
            String[] p = line.split("\\|");
            if (p.length >= 2 && p[0].equals(student.getId()) && p[1].equals(bookingId)){
                return true;
            }
        }
        return false;
    }

    // view - cancelled bookings the student has not been told about yet
    public List<Booking> getNewCancelledBookings(){
        List<Booking> list = new ArrayList<>();
        for (Booking b : getBookingsCancelledByInstructor()){
            if (!isSeen(b.getBookingId())){
                list.add(b);
            }
        }
        return list;
    }

    // remember that the student was told, so the message only appears once
    public void markCancellationsSeen(List<Booking> bookings){
        List<String> lines = readLines(SEEN_FILE);
        for (Booking b : bookings){
            lines.add(student.getId() + "|" + b.getBookingId());
        }
        writeLines(SEEN_FILE, lines);
    }
}