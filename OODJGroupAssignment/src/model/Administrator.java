package model;

public class Administrator extends Staff{
    public Administrator(String id, String name, String email, String password, double salary) {
        super(id, name, email, password, Role.ADMINISTRATOR, salary);
    }

    @Override
    public String getMenu(){
        return "Administrator Dashboard - " + getName();
    }
}
