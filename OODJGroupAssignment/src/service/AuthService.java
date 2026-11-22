package service;

import java.io.IOException;
import java.nio.file.*;
import model.*;

import model.*;

public class AuthService{
    // user's data file
    private static final String FILE = "data/users.txt";
    
    // file to object User
    private User parse(String line){
        //separate data with symbol |
        String[] data = line.split("\\|");
        
        //error handling, data incomplete
        if (data.length < 6){
            return null;
        }
        
        //save user's role
        String role = data[4];
        
        if (role.equals("STUDENT")){
            return new Student(data[0],data[1],data[2],data[3], data[5]); // 5 --> course program
        }
        
        // change string into double, all staff have salary 
        double salary = Double.parseDouble(data[5]);
        
        if (role.equals("MANAGER")){
            return new Manager(data[0],data[1],data[2],data[3],salary);
        }
        
        if (role.equals("ADMINISTRATOR")){
            return new Administrator(data[0],data[1],data[2],data[3],salary);
        }
        
        if (role.equals("INSTRUCTOR")){
            return new Instructor(data[0],data[1],data[2],data[3],salary,data[6],Double.parseDouble(data[7]));
        }
        
        if (role.equals("FACILITIES_OFFICER")){
            return new FacilitiesOfficer(data[0],data[1],data[2],data[3],salary);
        }
        
        if (role.equals("ATTENDANCE_OFFICER")){
            return new AttendanceOfficer(data[0],data[1],data[2],data[3],salary);
        }
        
        //role is not known
        return null;
    }
    
    // login using email and password
    public User login(String email, String password){
        // error handling (no empty email and password)
        if (email.trim().isEmpty() || password.trim().isEmpty()){
            System.out.println("Email and password cannot be empty.");
            return null;
        } else {
            try {
                //read data from file
                for (String line: Files.readAllLines(Paths.get(FILE))){
                    // call the methods to change text into object User
                    User user = parse(line);
                    if (user != null && user.getEmail().equalsIgnoreCase(email.trim()) && user.getPassword().equals(password)){
                        return user;
                    }
                }
                System.out.println("Wrong email or password. Please try again.");
                return null;
            } catch (IOException e){
                //error when reading file
                System.out.println("Cannot read file.");
                return null;
            }
        }
    }
}