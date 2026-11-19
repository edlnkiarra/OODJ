package service;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import model.Administrator;

public class AdministratorService {

    private static final String FILE = "users.txt";

    private List<String> readLines() {
        try {
            return Files.exists(Paths.get(FILE))
                    ? Files.readAllLines(Paths.get(FILE))
                    : new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void writeLines(List<String> lines) {
        try {
            Files.write(Paths.get(FILE), lines);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Administrator parse(String line) {
        String[] p = line.split("\\|");

        if (p.length < 6 || !p[4].equals("ADMINISTRATOR"))
            return null;

        return new Administrator(
                p[0],
                p[1],
                p[2],
                p[3],
                Double.parseDouble(p[5])
        );
    }

    public List<Administrator> getAll() {
        List<Administrator> admins = new ArrayList<>();

        for (String line : readLines()) {
            Administrator a = parse(line);
            if (a != null) admins.add(a);
        }

        return admins;
    }

    public List<Administrator> search(String keyword) {
        List<Administrator> result = new ArrayList<>();

        for (Administrator a : getAll()) {
            if (a.getId().contains(keyword)
                    || a.getName().toLowerCase().contains(keyword.toLowerCase())
                    || a.getEmail().toLowerCase().contains(keyword.toLowerCase())) {

                result.add(a);
            }
        }

        return result;
    }

    private String generateId() {
        return String.format("A%03d", getAll().size() + 1);
    }

    public void add(String name, String email, String password, double salary) {

        Administrator admin = new Administrator(
                generateId(),
                name,
                email,
                password,
                salary
        );

        List<String> lines = readLines();
        lines.add(admin.toFileString());
        writeLines(lines);
    }

    public void update(String id, String name, String email,
                       String password, double salary) {

        List<String> lines = readLines();

        for (int i = 0; i < lines.size(); i++) {

            Administrator a = parse(lines.get(i));

            if (a != null && a.getId().equals(id)) {

                lines.set(i,
                        new Administrator(
                                id,
                                name,
                                email,
                                password,
                                salary
                        ).toFileString());

                writeLines(lines);
                return;
            }
        }
    }

    public void delete(String id) {

        List<String> lines = readLines();

        for (int i = 0; i < lines.size(); i++) {

            Administrator a = parse(lines.get(i));

            if (a != null && a.getId().equals(id)) {
                lines.remove(i);
                writeLines(lines);
                return;
            }
        }
    }
}
