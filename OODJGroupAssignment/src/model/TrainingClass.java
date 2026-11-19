package model;

public class TrainingClass {
    private String classId;
    private String id; // ID Instructor 
    private String discipline;
    private String schedule;
    private int capacity;
    private double fee;
    private String status;

    public TrainingClass(String classId, String id, String discipline,
                         String schedule, int capacity, double fee, String status) {
        this.classId = classId;
        this.id = id;
        this.discipline = discipline;
        this.schedule = schedule;
        this.capacity = capacity;
        this.fee = fee;
        this.status = status;
    }

    public String getClassId(){ 
        return classId; 
    }
    public void setClassId(String classId){ 
        this.classId = classId; 
    }

    public String getId(){ 
        return id; 
    }
    public void setId(String id){ 
        this.id = id; 
    }

    public String getDiscipline(){ 
        return discipline; 
    }
    public void setDiscipline(String discipline){ 
        this.discipline = discipline; 
    }

    public String getSchedule(){ 
        return schedule; 
    }
    public void setSchedule(String schedule){ 
        this.schedule = schedule;
    }

    public int getCapacity(){ 
        return capacity;
    }
    public void setCapacity(int capacity){
        this.capacity = capacity;
    }

    public double getFee(){ 
        return fee;
    }
    public void setFee(double fee){ 
        this.fee = fee;
    }

    public String getStatus(){
        return status;
    }
    public void setStatus(String status){ 
        this.status = status;
    }

    public String toFileString(){
        return classId + "|" + id + "|" + discipline + "|" + schedule + "|" + capacity + "|" + fee + "|" + status;
    }
}
