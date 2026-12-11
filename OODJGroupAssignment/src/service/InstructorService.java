package service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import model.FacilityIssue;
import model.Rating;
import model.TrainingClass;
import model.Booking;

public class InstructorService {

    public static final String CLASSES_FILE = "data/classes.txt";
    public static final String ISSUES_FILE = "data/facility_issues.txt";
    public static final String RATINGS_FILE = "data/ratings.txt";
    public static final String BOOKINGS_FILE = "data/bookings.txt";

    private static final DateTimeFormatter SCHEDULE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // file helpers 

    // read all lines from text file
    private List<String> readLines(String file){
        try{
            return new ArrayList<>(Files.readAllLines(Paths.get(file)));
        } catch (IOException e){
            throw new RuntimeException("Cannot read " + file);
        }
    }

    // overwrite a text file with updated lines
    private void writeLines(String file, List<String> lines){
        try{
            Files.write(Paths.get(file), lines);
        } catch (IOException e){
            throw new RuntimeException("Cannot write " + file);
        }
    }

    // ==================== MANAGE CLASS SCHEDULE 

    // ClassID|InstructorID|Discipline|Schedule|Capacity|Fee|Status
    private TrainingClass parseClass(String line){
        String[] p = line.split("\\|");
        if (p.length < 7){
            return null;
        }
        return new TrainingClass(p[0], p[1], p[2], p[3],
                Integer.parseInt(p[4]), Double.parseDouble(p[5]), p[6]);
    }

    // read all classes from the file
    private List<TrainingClass> getAllClasses(){
        List<TrainingClass> list = new ArrayList<>();
        for (String line : readLines(CLASSES_FILE)){
            TrainingClass c = parseClass(line);
            if (c != null){
                list.add(c);
            }
        }
        return list;
    }

    // get classes belonging to one instructor
    public List<TrainingClass> getClassesByInstructor(String instructorId){
        List<TrainingClass> list = new ArrayList<>();
        for (TrainingClass c : getAllClasses()){
            if (c.getId().equals(instructorId)){
                list.add(c);
            }
        }
        return list;
    }

    // search classes (by class ID, discipline, schedule or status)
    public List<TrainingClass> searchClasses(String instructorId, String keyword){
        String k = keyword.toLowerCase().trim();
        List<TrainingClass> result = new ArrayList<>();
        for (TrainingClass c : getClassesByInstructor(instructorId)){
            if (c.getClassId().toLowerCase().contains(k)
                    || c.getDiscipline().toLowerCase().contains(k)
                    || c.getSchedule().toLowerCase().contains(k)
                    || c.getStatus().toLowerCase().contains(k)){
                result.add(c);
            }
        }
        return result;
    }

    // generate next class ID (highest number + 1)
    private String generateClassId(){
        int max = 0;
        for (TrainingClass c : getAllClasses()){
            int number = Integer.parseInt(c.getClassId().substring(1));
            if (number > max){
                max = number;
            }
        }
        return String.format("C%03d", max + 1);
    }

    // schedule must be a real date in the format yyyy-MM-dd HH:mm
    private boolean isValidSchedule(String schedule){
        try{
            LocalDateTime time = LocalDateTime.parse(schedule.trim(), SCHEDULE_FORMAT);
            return time.format(SCHEDULE_FORMAT).equals(schedule.trim());
        } catch (DateTimeParseException e){
            return false;
        }
    }

    // validate class fields and make sure there is no time clash
    private void validateClass(String instructorId, String discipline, String schedule,
                               int capacity, double fee, String ownClassId){
        if (discipline.trim().isEmpty()){
            throw new IllegalArgumentException("Discipline cannot be empty.");
        }
        if (discipline.contains("|")){
            throw new IllegalArgumentException("Character '|' is not allowed.");
        }
        if (!isValidSchedule(schedule)){
            throw new IllegalArgumentException("Schedule must be yyyy-MM-dd HH:mm (e.g. 2026-12-01 10:00).");
        }
        if (capacity <= 0){
            throw new IllegalArgumentException("Capacity must be more than 0.");
        }
        if (fee <= 0){
            throw new IllegalArgumentException("Fee must be more than 0.");
        }
        // the same instructor cannot have two active classes at the same time
        for (TrainingClass c : getClassesByInstructor(instructorId)){
            if (c.getStatus().equals("ACTIVE")
                    && c.getSchedule().equals(schedule.trim())
                    && !c.getClassId().equals(ownClassId)){
                throw new IllegalArgumentException("You already have a class at that time.");
            }
        }
    }

    // add a new active class
    public void addClass(String instructorId, String discipline, String schedule,
                         int capacity, double fee){
        validateClass(instructorId, discipline, schedule, capacity, fee, "");
        TrainingClass c = new TrainingClass(generateClassId(), instructorId,
                discipline.trim(), schedule.trim(), capacity, fee, "ACTIVE");
        List<String> lines = readLines(CLASSES_FILE);
        lines.add(c.toFileString());
        writeLines(CLASSES_FILE, lines);
    }

    // update an instructor's own class, unless it is already cancelled
    public void updateClass(String classId, String instructorId, String discipline,
                            String schedule, int capacity, double fee){
        validateClass(instructorId, discipline, schedule, capacity, fee, classId);
        List<String> lines = readLines(CLASSES_FILE);
        for (int i = 0; i < lines.size(); i++){
            TrainingClass c = parseClass(lines.get(i));
            if (c != null && c.getClassId().equals(classId) && c.getId().equals(instructorId)){
                if (c.getStatus().equals("CANCELLED")){
                    throw new IllegalArgumentException("Cancelled class cannot be updated.");
                }
                int booked = countActiveBookings(classId);
                if (capacity < booked){
                    throw new IllegalArgumentException("Capacity cannot be less than the " + booked
                            + " student(s) already booked.");
                }
                c.setDiscipline(discipline.trim());
                c.setSchedule(schedule.trim());
                c.setCapacity(capacity);
                c.setFee(fee);
                lines.set(i, c.toFileString());
                writeLines(CLASSES_FILE, lines);
                return;
            }
        }
        throw new IllegalArgumentException("Class not found.");
    }
    
    // how many active (BOOKED) bookings a class has
    private int countActiveBookings(String classId){
        if (!Files.exists(Paths.get(BOOKINGS_FILE))){
            return 0;
        }
        int count = 0;
        for (String line : readLines(BOOKINGS_FILE)){
            String[] p = line.split("\\|");
            if (p.length >= 5 && p[2].equals(classId) && p[4].equals("BOOKED")){
                count++;
            }
        }
        return count;
    }

    // cancel active bookings for a cancelled class and return how many were cancelled
    private int cancelBookingsOfClass(String classId){
        // no bookings file means no booking to cancel
        if (!Files.exists(Paths.get(BOOKINGS_FILE))){
            return 0;
        }
        int count = 0;
        List<String> lines = readLines(BOOKINGS_FILE);
        for (int i = 0; i < lines.size(); i++){
            String[] p = lines.get(i).split("\\|");
            if (p.length < 5){
                continue;
            }
            Booking b = new Booking(p[0], p[1], p[2], p[3], p[4]);
            if (b.getClassId().equals(classId) && b.getStatus().equals("BOOKED")){
                b.setStatus("CANCELLED");
                lines.set(i, b.toFileString());
                count++;
            }
        }
        
        if (count > 0){
            writeLines(BOOKINGS_FILE, lines);
        }
        return count;
    }
    
    // cancel a class and also cancel its bookings
    public int cancelClass(String classId, String instructorId){
        List<String> lines = readLines(CLASSES_FILE);
        for (int i = 0; i < lines.size(); i++){
            TrainingClass c = parseClass(lines.get(i));
            if (c != null && c.getClassId().equals(classId) && c.getId().equals(instructorId)){
                if (c.getStatus().equals("CANCELLED")){
                    throw new IllegalArgumentException("Class is already cancelled.");
                }
                c.setStatus("CANCELLED");
                lines.set(i, c.toFileString());
                writeLines(CLASSES_FILE, lines);
                return cancelBookingsOfClass(classId);   // <-- new
            }
        }
        throw new IllegalArgumentException("Class not found.");
    }

    // ==================== ISSUE FACILITY PROBLEMS

    // IssueID|InstructorID|LocationOrItem|Description|Status|ReportedDate
    private FacilityIssue parseIssue(String line){
        String[] p = line.split("\\|");
        if (p.length < 6){
            return null;
        }
        return new FacilityIssue(p[0], p[1], p[2], p[3], p[4], p[5]);
    }

    // read all facility issues from file
    private List<FacilityIssue> getAllIssues(){
        List<FacilityIssue> list = new ArrayList<>();
        for (String line : readLines(ISSUES_FILE)){
            FacilityIssue f = parseIssue(line);
            if (f != null){
                list.add(f);
            }
        }
        return list;
    }

    // get facility issues reported by this instructor
    public List<FacilityIssue> getIssuesByInstructor(String instructorId){
        List<FacilityIssue> list = new ArrayList<>();
        for (FacilityIssue f : getAllIssues()){
            if (f.getId().equals(instructorId)){
                list.add(f);
            }
        }
        return list;
    }

    // search by issue ID, location, description or status
    public List<FacilityIssue> searchIssues(String instructorId, String keyword){
        String k = keyword.toLowerCase().trim();
        List<FacilityIssue> result = new ArrayList<>();
        for (FacilityIssue f : getIssuesByInstructor(instructorId)){
            if (f.getIssueId().toLowerCase().contains(k)
                    || f.getLocationOrItem().toLowerCase().contains(k)
                    || f.getDescription().toLowerCase().contains(k)
                    || f.getStatus().toLowerCase().contains(k)){
                result.add(f);
            }
        }
        return result;
    }

    // create the next facility issue ID
    private String generateIssueId(){
        int max = 0;
        for (FacilityIssue f : getAllIssues()){
            int number = Integer.parseInt(f.getIssueId().substring(2));
            if (number > max){
                max = number;
            }
        }
        return String.format("FI%03d", max + 1);
    }

    // check location and description are valid
    private void validateIssue(String location, String description){
        if (location.trim().isEmpty()){
            throw new IllegalArgumentException("Location or item cannot be empty.");
        }
        if (description.trim().isEmpty()){
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        if (location.contains("|") || description.contains("|")){
            throw new IllegalArgumentException("Character '|' is not allowed.");
        }
    }

    // add a new issue starting as PENDING with today's date
    public void addIssue(String instructorId, String location, String description){
        validateIssue(location, description);
        FacilityIssue f = new FacilityIssue(generateIssueId(), instructorId,
                location.trim(), description.trim(), "PENDING", LocalDate.now().toString());
        List<String> lines = readLines(ISSUES_FILE);
        lines.add(f.toFileString());
        writeLines(ISSUES_FILE, lines);
    }

    // update own issue only while it is still PENDING
    public void updateIssue(String issueId, String instructorId,
                            String location, String description){
        validateIssue(location, description);
        List<String> lines = readLines(ISSUES_FILE);
        for (int i = 0; i < lines.size(); i++){
            FacilityIssue f = parseIssue(lines.get(i));
            if (f != null && f.getIssueId().equals(issueId) && f.getId().equals(instructorId)){
                if (!f.getStatus().equals("PENDING")){
                    throw new IllegalArgumentException("Only PENDING issues can be changed.");
                }
                f.setLocationOrItem(location.trim());
                f.setDescription(description.trim());
                lines.set(i, f.toFileString());
                writeLines(ISSUES_FILE, lines);
                return;
            }
        }
        throw new IllegalArgumentException("Issue not found.");
    }

    // delete own issue only while it is still PENDING
    public void deleteIssue(String issueId, String instructorId){
        List<String> lines = readLines(ISSUES_FILE);
        for (int i = 0; i < lines.size(); i++){
            FacilityIssue f = parseIssue(lines.get(i));
            if (f != null && f.getIssueId().equals(issueId) && f.getId().equals(instructorId)){
                if (!f.getStatus().equals("PENDING")){
                    throw new IllegalArgumentException("Only PENDING issues can be deleted.");
                }
                lines.remove(i);
                writeLines(ISSUES_FILE, lines);
                return;
            }
        }
        throw new IllegalArgumentException("Issue not found.");
    }

    // ==================== VIEW INSTRUCTOR RATING

    // RatingID|StudentID|InstructorID|ClassID|Score|Comment
    private Rating parseRating(String line){
        String[] p = line.split("\\|", -1);
        if (p.length < 6){
            return null;
        }
        return new Rating(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]), p[5]);
    }

    // get all ratings given to this instructor
    public List<Rating> getRatingsByInstructor(String instructorId){
        List<Rating> list = new ArrayList<>();
        for (String line : readLines(RATINGS_FILE)){
            Rating r = parseRating(line);
            if (r != null && r.getInstructorId().equals(instructorId)){
                list.add(r);
            }
        }
        return list;
    }

    // search ratings by class ID, score or comment
    public List<Rating> searchRatings(String instructorId, String keyword){
        String k = keyword.toLowerCase().trim();
        List<Rating> result = new ArrayList<>();
        for (Rating r : getRatingsByInstructor(instructorId)){
            if (r.getClassId().toLowerCase().contains(k)
                    || String.valueOf(r.getScore()).equals(k)
                    || r.getComment().toLowerCase().contains(k)){
                result.add(r);
            }
        }
        return result;
    }
    
    // calculate average rating score (returns 0 if no rating yet)
    public double getAverageRating(String instructorId){
        List<Rating> list = getRatingsByInstructor(instructorId);
        if (list.isEmpty()){
            return 0;   
        }
        double total = 0;
        for (Rating r : list){
            total += r.getScore();
        }
        return total / list.size();
    }
}