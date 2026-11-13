package util;

import java.io.*;
import java.util.ArrayList;

public class FileHandler {

    // Baca semua baris dari file txt (baris kosong dilewati)
    public static ArrayList<String> readFile(String path) {
        ArrayList<String> lines = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(path));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) lines.add(line);
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Cannot read file: " + path);
        }
        return lines;
    }
}