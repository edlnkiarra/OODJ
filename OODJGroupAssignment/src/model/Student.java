package model;

public class Student extends User {
    private String martialArt; // Karate, Judo, ato apa 

    public Student(String id, String name, String email, String password, String martialArt) {
        super(id, name, email, password, Role.STUDENT);
        this.martialArt = martialArt;
    }

    public String getMartialArt(){
        return martialArt; 
    }
    public void setMartialArt(String martialArt){ 
        this.martialArt= martialArt; 
    }

    @Override
    public String getMenu() {
        return "Student Dashboard - " + getName();
    }

    @Override
    public String toFileString() {
        return super.toFileString() + "|" + martialArt;
    }
}
