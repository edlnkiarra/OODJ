package model;

public class Booking {
    private String bookingId;
    private String id; // ID Student
    private String classId;
    private String bookingDate; // Format: yyyy-MM-dd
    private String status;

    public Booking(String bookingId, String id, String classId, String bookingDate, String status) {
        this.bookingId = bookingId;
        this.id = id;
        this.classId = classId;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    public String getBookingId(){ 
        return bookingId; 
    }
    public void setBookingId(String bookingId){
        this.bookingId = bookingId; 
    }

    public String getId(){ 
        return id; 
    }
    public void setId(String id){ 
        this.id = id;
    }

    public String getClassId(){ 
        return classId; 
    }
    public void setClassId(String classId){ 
        this.classId = classId; 
    }

    public String getBookingDate(){ 
        return bookingDate; 
    }
    public void setBookingDate(String bookingDate){ 
        this.bookingDate = bookingDate;
    }

    public String getStatus(){ 
        return status; 
    }
    public void setStatus(String status){ 
        this.status = status; 
    }

    public String toFileString(){
        return bookingId + "|" + id + "|" + classId + "|" + bookingDate + "|" + status;
    }
}
