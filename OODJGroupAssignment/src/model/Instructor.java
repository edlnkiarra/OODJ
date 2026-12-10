package model;

public class Instructor extends Staff {
    private String specialization;
    private double averageRating;

    public Instructor(String id, String name, String email, String password, double salary,
                      String specialization) {
        super(id, name, email, password, Role.INSTRUCTOR, salary);
        this.specialization = specialization;
    }

    public String getSpecialization(){
        return specialization; 
    }
    public void setSpecialization(String specialization){ 
        this.specialization = specialization; 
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