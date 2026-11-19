package model;

public class Rating {
    private String ratingId;
    private String studentId;
    private String instructorId;
    private String classId;
    private int score;
    private String comment;

    public Rating(String ratingId, String studentId, String instructorId, String classId, int score, String comment) {
        this.ratingId = ratingId;
        this.studentId = studentId;
        this.instructorId = instructorId;
        this.classId = classId;
        this.score = score;
        this.comment = comment;
    }

    public String getRatingId() { return ratingId; }
    public void setRatingId(String ratingId) { this.ratingId = ratingId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getInstructorId() { return instructorId; }
    public void setInstructorId(String instructorId) { this.instructorId = instructorId; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String toFileString() {
        return ratingId + "|" + studentId + "|" + instructorId + "|" + classId + "|" + score + "|" + comment;
    }
}
