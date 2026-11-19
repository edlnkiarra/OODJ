package model;

public class Attendance {
    private String attendanceId;
    private String classId;
    private String id; // ID Student
    private String date; // Format: yyyy-MM-dd
    private String status;

    public Attendance(String attendanceId, String classId, String id, String date, String status) {
        this.attendanceId = attendanceId;
        this.classId = classId;
        this.id = id;
        this.date = date;
        this.status = status;
    }

    public String getAttendanceId() { return attendanceId; }
    public void setAttendanceId(String attendanceId) { this.attendanceId = attendanceId; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toFileString() {
        return attendanceId + "|" + classId + "|" + id + "|" + date + "|" + status;
    }
}
