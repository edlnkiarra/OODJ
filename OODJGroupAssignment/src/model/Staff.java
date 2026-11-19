package model;

public abstract class Staff extends User {
    private double salary;

    public Staff(String id, String name, String email, String password, Role role, double salary){
        super(id, name, email, password, role);
        this.salary = salary;
    }

    public double getSalary(){ 
        return salary;
    }
    public void setSalary(double salary){ 
        this.salary = salary;
    }

    @Override
    public String toFileString() {
        return super.toFileString() + "|" + salary;
    }
}