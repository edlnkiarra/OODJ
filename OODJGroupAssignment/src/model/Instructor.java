package model;

public class Instructor extends Staff {
    private String specialization;
    private double averageRating;

    public Instructor(String id, String name, String email, String password, double salary,
                      String specialization, double averageRating) {
        super(id, name, email, password, Role.INSTRUCTOR, salary);
        this.specialization = specialization;
        this.averageRating = averageRating;
    }

    public String getSpecialization(){
        return specialization; 
    }
    public void setSpecialization(String specialization){ 
        this.specialization = specialization; 
    }

    public double getAverageRating(){ 
        return averageRating;
    }
    public void setAverageRating(double averageRating){
        this.averageRating = averageRating; 
    }

    @Override
    public String getMenu() {
        return "Instructor Dashboard - " + getName();
    }

    @Override
    public String toFileString() {
        return super.toFileString() + "|" + specialization + "|" + averageRating;
    }
}