package util;

import java.io.IOException;
import java.nio.file.*;
import java.util.Arrays;
import java.util.List;

public class DataInitializer {
    private static final String USERS_FILE = "users.txt";
    private static final String PAYMENTS_FILE = "payments.txt";

    private static final List<String> DEFAULT_USERS = Arrays.asList(
        "M001|Arthur Morgan|arthur.manager@gmail.com|1234|MANAGER|5500.0",
        "M002|Beatrice Vance|beatrice.manager@gmail.com|1234|MANAGER|5400.0",
        "M003|Caleb Sterling|caleb.manager@gmail.com|1234|MANAGER|5600.0",
        "M004|Diana Mercer|diana.manager@gmail.com|1234|MANAGER|5300.0",
        "M005|Ethan Cole|ethan.manager@gmail.com|1234|MANAGER|5500.0",
        "A001|Chloe Bennett|chloe.admin@gmail.com|1234|ADMINISTRATOR|3500.0",
        "A002|Daniel Hayes|daniel.admin@gmail.com|1234|ADMINISTRATOR|3600.0",
        "A003|Evelyn Brooks|evelyn.admin@gmail.com|1234|ADMINISTRATOR|3400.0",
        "A004|Felix Grant|felix.admin@gmail.com|1234|ADMINISTRATOR|3550.0",
        "A005|Grace Lin|grace.admin@gmail.com|1234|ADMINISTRATOR|3500.0",
        "I001|Kenji Sato|kenji.coach@gmail.com|1234|INSTRUCTOR|4200.0|Karate|4.8",
        "I002|Liam OConnor|liam.coach@gmail.com|1234|INSTRUCTOR|4100.0|Judo|4.6",
        "I003|Maya Lin|maya.coach@gmail.com|1234|INSTRUCTOR|4300.0|Taekwondo|4.9",
        "I004|Noah Vance|noah.coach@gmail.com|1234|INSTRUCTOR|4000.0|MMA|4.5",
        "I005|Olivia Reid|olivia.coach@gmail.com|1234|INSTRUCTOR|4150.0|Muay Thai|4.7",
        "S001|Lucas Thorne|lucas.student@gmail.com|1234|STUDENT|Karate",
        "S002|Mia Alvarez|mia.student@gmail.com|1234|STUDENT|Judo",
        "S003|Nathaniel Cross|nathaniel.student@gmail.com|1234|STUDENT|Taekwondo",
        "S004|Sophia Patel|sophia.student@gmail.com|1234|STUDENT|MMA",
        "S005|Theo Jenkins|theo.student@gmail.com|1234|STUDENT|Muay Thai",
        "F001|Hannah Abbott|hannah.facility@gmail.com|1234|FACILITIES_OFFICER|3200.0",
        "F002|Isaac Bell|isaac.facility@gmail.com|1234|FACILITIES_OFFICER|3300.0",
        "F003|Jasmine Kaur|jasmine.facility@gmail.com|1234|FACILITIES_OFFICER|3150.0",
        "F004|Kevin Park|kevin.facility@gmail.com|1234|FACILITIES_OFFICER|3250.0",
        "F005|Lauren Shaw|lauren.facility@gmail.com|1234|FACILITIES_OFFICER|3200.0",
        "T001|Owen Miller|owen.att@gmail.com|1234|ATTENDANCE_OFFICER|3000.0",
        "T002|Penelope Fox|penelope.att@gmail.com|1234|ATTENDANCE_OFFICER|3100.0",
        "T003|Quentin Ross|quentin.att@gmail.com|1234|ATTENDANCE_OFFICER|3050.0",
        "T004|Rachel Kim|rachel.att@gmail.com|1234|ATTENDANCE_OFFICER|3000.0",
        "T005|Samuel Wright|samuel.att@gmail.com|1234|ATTENDANCE_OFFICER|3150.0"
    );

    // Call once at program start. Only creates files that do not exist yet,
    // so existing data is never overwritten.
    public static void init() {
        try {
            Path users = Paths.get(USERS_FILE);
            if (!Files.exists(users)) {
                Files.write(users, DEFAULT_USERS);
            }
            Path payments = Paths.get(PAYMENTS_FILE);
            if (!Files.exists(payments)) {
                Files.createFile(payments);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize data files: " + e.getMessage());
        }
    }
}
