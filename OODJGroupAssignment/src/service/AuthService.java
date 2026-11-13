package service;

import java.util.ArrayList;
import model.User;
import util.FileHandler;

public class AuthService {

    // Return User kalau login benar, null kalau salah
    public User login(String username, String password) {
        ArrayList<String> lines = FileHandler.readFile("data/users.txt");

        for (String line : lines) {
            // User.fromFileString() sudah tahu urutan kolom yang benar
            // (id|username|password|name|email|role[|specialty]) dan sudah
            // bikin subclass yang tepat (Manager/Student/dst). Jadi tidak perlu
            // split dan cek kolom manual di sini.
            User user = User.fromFileString(line);
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }
}
