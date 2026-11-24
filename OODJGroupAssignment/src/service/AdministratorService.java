package service;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import model.Administrator;

public class AdministratorService{
    // path to the text file (one record per line, separated by |)
    public static final String FILE ="data/users.txt";
    
    // read all lines from the file so other methods can view or edit them
    private List<String> readLines(){
        try{
            return new ArrayList<>(Files.readAllLines(Paths.get(FILE)));
        } catch (IOException e){
            throw new RuntimeException("Cannot read "+FILE);
        }
    }
    
    // override the file with updated lines
    private void writeLines(List<String> lines){
        try{
            Files.write(Paths.get(FILE), lines);
        } catch (IOException e){
            throw new RuntimeException("Cannot write "+FILE);
        }
    }
    
    // convert lines into Administrator object (return null if not admin)
    private Administrator parse(String line){
        String[] p = line.split("\\|");
        if (p.length < 6 || !p[4].equals("ADMINISTRATOR")){
            return null;
        }
        return new Administrator(p[0], p[1], p[2], p[3], Double.parseDouble(p[5]));
    }
    
    // view - read the file and collects valid Admin records
    public List<Administrator> getAll(){
        List<Administrator> list = new ArrayList<>();
        for (String line : readLines()){
            Administrator a = parse(line);
            if (a != null){
                list.add(a);
            }
        }
        return list;
    }
    
    // search - case insensitive match (ID, name, or email)
    public List<Administrator> search(String keyword){
        String k = keyword.toLowerCase().trim();
        List<Administrator> result = new ArrayList<>();
        for (Administrator a : getAll()){
            if (a.getId().toLowerCase().contains(k)
                    || a.getName().toLowerCase().contains(k)
                    || a.getEmail().toLowerCase().contains(k)){
                result.add(a);            
            }
        }
        return result;
    }
    
    // generate ID (with highest number increments by 1)
    private String generateId(){
        int max =0;
        for (Administrator a : getAll()){
            int number = Integer.parseInt(a.getId().substring(1));
            if (number > max){
                max = number;
            }
        }
        return String.format("A%03d", max +1);
    }
    
    // ** validate input 
    private void validate(String name, String email, String password, double salary, String ownId){
        if (name.trim().isEmpty()){
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (!email.contains("@") || !email.contains(".")){
            throw new IllegalArgumentException("Email is not valid.");
        }
        if (password.length() < 4){
            throw new IllegalArgumentException("Password must be at least 4 char.");
        }
        if (salary <= 0){
            throw new IllegalArgumentException("Salary must be more than 0.");
        }
        if (name.contains("|") || email.contains("|") || password.contains("|")){
            throw new IllegalArgumentException("Character '|' is not allowed.");
        }
        for (String line : readLines()){
            String[] p = line.split("\\|");
            if (p.length > 2 && p[2].equalsIgnoreCase(email) && !p[0].equals(ownId)){
            throw new IllegalArgumentException("Email already in use.");
            }
        }
    }
    
    // add - validates input, generate next ID, append new line, save file
    public void add(String name, String email, String password, double salary){
        validate(name, email, password, salary, "");
        Administrator admin = new Administrator(generateId(), name.trim(), email.trim(), password, salary);
        List<String> lines = readLines();
        lines.add(admin.toFileString());
        writeLines(lines);
    }
    
    // ** update - validate input, locate matching keyword, replace it, save the file
    public void update(String id, String name, String email, String password, double salary){
        validate(name, email, password, salary, id);
        List<String> lines = readLines();
        for (int i = 0; i < lines.size(); i++){
            Administrator a = parse(lines.get(i));
            if (a != null && a.getId().equals(id)){
                Administrator updated = new Administrator(id, name.trim(), email.trim(), password, salary);
                lines.set(i, updated.toFileString());
                writeLines(lines);  
                return;
            }
        }
        throw new IllegalArgumentException("Administrator not found.");
    }
    
    // delete - locate matching with keyword, remove from list, save file
    public void delete(String id){
        List<String> lines = readLines();
        for (int i = 0; i < lines.size(); i++){
            Administrator a = parse(lines.get(i));
            if (a != null && a.getId().equals(id)){
                lines.remove(i);
                writeLines(lines);
                return;
            }
        }
        throw new IllegalArgumentException("Administrator not found.");
    }
}