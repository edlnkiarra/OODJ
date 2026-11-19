package model;

public class Manager extends Staff{
    public Manager(String id, String name, String email, String password, double salary) {
        super(id, name, email, password, Role.MANAGER, salary);
    }

    @Override
    public String getMenu(){
        return "Manager Dashboard - " + getName();
    }
}
