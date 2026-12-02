//**
package service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class InstructorService {
    private static final String CLASSES_FILE = "data/classes.txt";
    private static final String ISSUES_FILE = "data/facility_issues.txt";
    private static final String RATINGS_FILE = "data/ratings.txt";
    private static final String USERS_FILE = "data/users.txt";

    // ================= file helpers =================

    // Read all lines from a file; return an empty list if the file does not exist yet
    private List<String> readLines(String file) {
        try {
            Path path = Paths.get(file);
            if (!Files.exists(path)) {
                return new ArrayList<>();
            }
            return new ArrayList<>(Files.readAllLines(path));
        } catch (IOException e) {
            throw new RuntimeException("Cannot read " + file);
        }
    }

    // Overwrite the file with the updated list of lines
    private void writeLines(String file, List<String> lines) {
        try {
            Files.write(Paths.get(file), lines);
        } catch (IOException e) {
            throw new RuntimeException("Cannot write " + file);
        }
    }

    // Generate the next ID from a given prefix and highest existing number (e.g., FI001 -> FI002)
    private String generateNextId(String prefix, String file) {
        int max = 0;
        for (String line : readLines(file)) {
            String[] p = line.split("\\|");
            if (p.length > 0 && p[0].trim().startsWith(prefix) && p[0].trim().length() > prefix.length()) {
                try {
                    int number = Integer.parseInt(p[0].trim().substring(prefix.length()));
                    if (number > max) {
                        max = number;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore records whose ID suffix is not a valid integer
                }
            }
        }
        return String.format(prefix + "%03d", max + 1);
    }

    // ================= classes =================

    // Convert a line (ClassID|InstructorID|Discipline|Schedule|Capacity|Fee|Status) into a TrainingClass object
    private TrainingClass parseClass(String line) {
        String[] p = line.split("\\|");
        if (p.length < 7) {
            return null;
        }
        return new TrainingClass(
            p[0].trim(),
            p[1].trim(),
            p[2].trim(),
            p[3].trim(),
            Integer.parseInt(p[4].trim()),
            Double.parseDouble(p[5].trim()),
            p[6].trim()
        );
    }

    // Retrieve all training classes assigned to the specified instructor
    public List<TrainingClass> getClassesByInstructor(String instructorId) {
        List<TrainingClass> result = new ArrayList<>();
        for (String line : readLines(CLASSES_FILE)) {
            TrainingClass tc = parseClass(line);
            if (tc != null && tc.getId().equalsIgnoreCase(instructorId.trim())) {
                result.add(tc);
            }
        }
        return result;
    }

    // Update the status of a class owned by the instructor and persist it to classes.txt
    public void updateClassStatus(String classId, String instructorId, String newStatus) {
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }

        List<String> lines = readLines(CLASSES_FILE);
        for (int i = 0; i < lines.size(); i++) {
            TrainingClass tc = parseClass(lines.get(i));
            if (tc != null
                    && tc.getClassId().equalsIgnoreCase(classId.trim())
                    && tc.getId().equalsIgnoreCase(instructorId.trim())) {
                tc.setStatus(newStatus.trim());
                lines.set(i, tc.toFileString());
                writeLines(CLASSES_FILE, lines);
                return;
            }
        }
        throw new IllegalArgumentException("Class not found.");
    }

    // ================= facility issues =================

    // Convert a line (IssueID|InstructorID|LocationOrItem|Description|Status|ReportedDate) into a FacilityIssue object
    private FacilityIssue parseIssue(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) {
            return null;
        }
        return new FacilityIssue(
            p[0].trim(),
            p[1].trim(),
            p[2].trim(),
            p[3].trim(),
            p[4].trim(),
            p[5].trim()
        );
    }

    // Retrieve facility issues reported by the specified instructor
    public List<FacilityIssue> getIssuesByInstructor(String instructorId) {
        List<FacilityIssue> result = new ArrayList<>();
        for (String line : readLines(ISSUES_FILE)) {
            FacilityIssue issue = parseIssue(line);
            if (issue != null && issue.getId().equalsIgnoreCase(instructorId.trim())) {
                result.add(issue);
            }
        }
        return result;
    }

    // Submit a new facility issue with PENDING status and today's date
    public void reportIssue(String instructorId, String locationOrItem, String description) {
        if (locationOrItem == null || locationOrItem.trim().isEmpty()) {
            throw new IllegalArgumentException("Location or item cannot be empty.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        // Prevent '|' characters from breaking pipe-delimited text storage
        if (locationOrItem.contains("|") || description.contains("|")) {
            throw new IllegalArgumentException("Character '|' is not allowed.");
        }

        String nextId = generateNextId("FI", ISSUES_FILE);
        String today = LocalDate.now().toString();

        FacilityIssue issue = new FacilityIssue(
            nextId,
            instructorId.trim(),
            locationOrItem.trim(),
            description.trim(),
            "PENDING",
            today
        );

        List<String> lines = readLines(ISSUES_FILE);
        lines.add(issue.toFileString());
        writeLines(ISSUES_FILE, lines);
    }

    // ================= ratings =================

    // Convert a line (RatingID|StudentID|InstructorID|ClassID|Score|Comment) into a Rating object
    private Rating parseRating(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) {
            return null;
        }
        return new Rating(
            p[0].trim(),
            p[1].trim(),
            p[2].trim(),
            p[3].trim(),
            Integer.parseInt(p[4].trim()),
            p[5].trim()
        );
    }

    // Retrieve all ratings and comments received by the specified instructor
    public List<Rating> getRatingsByInstructor(String instructorId) {
        List<Rating> result = new ArrayList<>();
        for (String line : readLines(RATINGS_FILE)) {
            Rating r = parseRating(line);
            if (r != null && r.getInstructorId().equalsIgnoreCase(instructorId.trim())) {
                result.add(r);
            }
        }
        return result;
    }

    // Calculate average rating score rounded to one decimal place
    public double calculateAverageRating(List<Rating> ratings) {
        if (ratings == null || ratings.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Rating r : ratings) {
            sum += r.getScore();
        }
        return Math.round((sum / ratings.size()) * 10.0) / 10.0;
    }

    // Sync the instructor's updated average rating back into users.txt
    public void syncInstructorAverageRating(String instructorId, double avgRating) {
        List<String> lines = readLines(USERS_FILE);
        for (int i = 0; i < lines.size(); i++) {
            String[] p = lines.get(i).split("\\|", -1);
            if (p.length >= 8
                    && p[0].trim().equalsIgnoreCase(instructorId.trim())
                    && p[4].trim().equals("INSTRUCTOR")) {
                p[7] = String.valueOf(avgRating);
                lines.set(i, String.join("|", p));
                writeLines(USERS_FILE, lines);
                return;
            }
        }
    }
}
