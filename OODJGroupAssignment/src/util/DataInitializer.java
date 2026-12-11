package util;

import java.io.IOException;
import java.nio.file.*;
import java.util.Arrays;
import java.util.List;

public class DataInitializer {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = "data/users.txt";
    private static final String PAYMENTS_FILE = "data/payments.txt";
    private static final String CLASSES_FILE = "data/classes.txt";
    private static final String ISSUES_FILE = "data/facility_issues.txt";
    private static final String RATINGS_FILE = "data/ratings.txt";
    private static final String ATTENDANCE_FILE = "data/attendance.txt";
    private static final String BOOKINGS_FILE = "data/bookings.txt";
    private static final String EQUIPMENT_FILE = "data/equipment.txt";

    private static final List<String> DEFAULT_USERS = Arrays.asList(
        "M001|Arthur Morgan|arthur@sda.com|1234|MANAGER|5500.0",
        "M002|Beatrice Vance|beatrice@sda.com|1234|MANAGER|5400.0",
        "M003|Caleb Sterling|caleb@sda.com|1234|MANAGER|5600.0",
        "M004|Diana Mercer|diana@sda.com|1234|MANAGER|5300.0",
        "M005|Ethan Cole|ethan@sda.com|1234|MANAGER|5500.0",
        "A001|Chloe Bennett|chloe@sda.com|1234|ADMINISTRATOR|3500.0",
        "A002|Daniel Hayes|daniel@sda.com|1234|ADMINISTRATOR|3600.0",
        "A003|Evelyn Brooks|evelyn@sda.com|1234|ADMINISTRATOR|3400.0",
        "A004|Felix Grant|felix@sda.com|1234|ADMINISTRATOR|3550.0",
        "A005|Grace Lin|grace@sda.com|1234|ADMINISTRATOR|3500.0",
        "I001|Kenji Sato|kenji@sda.com|1234|INSTRUCTOR|4200.0|Karate",
        "I002|Liam OConnor|liam@sda.com|1234|INSTRUCTOR|4100.0|Judo",
        "I003|Maya Lin|maya@sda.com|1234|INSTRUCTOR|4300.0|Taekwondo",
        "I004|Noah Vance|noah@sda.com|1234|INSTRUCTOR|4000.0|MMA",
        "I005|Olivia Reid|olivia@sda.com|1234|INSTRUCTOR|4150.0|Muay Thai",
        "S001|Lucas Thorne|lucas@sda.com|1234|STUDENT|Karate",
        "S002|Mia Alvarez|mia@sda.com|1234|STUDENT|Judo",
        "S003|Nathaniel Cross|nathaniel@sda.com|1234|STUDENT|Taekwondo",
        "S004|Sophia Patel|sophia@sda.com|1234|STUDENT|MMA",
        "S005|Theo Jenkins|theo@sda.com|1234|STUDENT|Muay Thai",
        "F001|Hannah Abbott|hannah@sda.com|1234|FACILITIES_OFFICER|3200.0",
        "F002|Isaac Bell|isaac@sda.com|1234|FACILITIES_OFFICER|3300.0",
        "F003|Jasmine Kaur|jasmine@sda.com|1234|FACILITIES_OFFICER|3150.0",
        "F004|Kevin Park|kevin@sda.com|1234|FACILITIES_OFFICER|3250.0",
        "F005|Lauren Shaw|lauren@sda.com|1234|FACILITIES_OFFICER|3200.0",
        "T001|Owen Miller|owen@sda.com|1234|ATTENDANCE_OFFICER|3000.0",
        "T002|Penelope Fox|penelope@sda.com|1234|ATTENDANCE_OFFICER|3100.0",
        "T003|Quentin Ross|quentin@sda.com|1234|ATTENDANCE_OFFICER|3050.0",
        "T004|Rachel Kim|rachel@sda.com|1234|ATTENDANCE_OFFICER|3000.0",
        "T005|Samuel Wright|samuel@sda.com|1234|ATTENDANCE_OFFICER|3150.0"
    );

    // format: PaymentID|BookingID|StudentID|Amount|Date|Method
    private static final List<String> DEFAULT_PAYMENTS = Arrays.asList(
        "P001|B001|S001|150.0|2025-01-12|Cash",
        "P002|B002|S002|200.0|2025-02-18|Card",
        "P003|B003|S003|175.0|2025-03-10|Transfer",
        "P004|B004|S004|220.0|2025-04-22|Card",
        "P005|B005|S005|180.0|2025-05-14|Cash",
        "P006|B006|S001|150.0|2025-06-19|Transfer",
        "P007|B007|S002|200.0|2025-07-15|Card",
        "P008|B008|S003|175.0|2025-08-25|Cash",
        "P009|B009|S004|220.0|2025-09-09|Transfer",
        "P010|B010|S005|180.0|2025-10-17|Card",
        "P011|B011|S001|150.0|2025-11-20|Transfer",
        "P012|B012|S002|200.0|2025-12-11|Cash",
        "P013|B013|S003|175.0|2026-01-08|Card",
        "P014|B014|S004|220.0|2026-01-24|Transfer",
        "P015|B015|S005|180.0|2026-02-14|Transfer",
        "P016|B016|S001|150.0|2026-02-27|Cash",
        "P017|B017|S002|200.0|2026-03-15|Card",
        "P018|B018|S003|175.0|2026-04-06|Cash",
        "P019|B019|S004|220.0|2026-04-28|Card",
        "P020|B020|S005|180.0|2026-05-19|Transfer",
        "P021|B021|S001|150.0|2026-06-10|Cash",
        "P022|B022|S002|200.0|2026-07-21|Transfer",
        "P023|B023|S003|175.0|2026-08-22|Card",
        "P024|B024|S004|220.0|2026-09-14|Cash",
        "P025|B025|S005|180.0|2026-10-05|Card",
        "P026|B026|S001|150.0|2026-10-29|Transfer",
        "P027|B027|S002|200.0|2026-11-01|Cash",
        "P028|B028|S003|175.0|2026-11-18|Card",
        "P029|B029|S004|220.0|2026-12-03|Transfer",
        "P030|B030|S005|180.0|2026-12-06|Cash"
    );

    // ClassID|InstructorID|Discipline|Schedule|Capacity|Fee|Status
    private static final List<String> DEFAULT_CLASSES = Arrays.asList(
        "C001|I001|Karate|2026-11-10 10:00|15|150.0|ACTIVE",
        "C002|I002|Judo|2026-11-11 10:00|15|200.0|ACTIVE",
        "C003|I003|Taekwondo|2026-11-12 10:00|15|175.0|ACTIVE",
        "C004|I004|MMA|2026-11-13 10:00|15|220.0|ACTIVE",
        "C005|I005|Muay Thai|2026-11-14 10:00|15|180.0|ACTIVE",
        "C006|I001|Karate|2026-11-17 10:00|15|150.0|ACTIVE",
        "C007|I001|Karate|2026-11-24 18:00|20|150.0|ACTIVE",
        "C008|I001|Karate|2026-12-15 10:00|15|150.0|ACTIVE",
        "C009|I001|Karate|2026-12-22 18:00|20|150.0|CANCELLED",
        "C010|I002|Judo|2026-11-18 10:00|15|200.0|ACTIVE",
        "C011|I002|Judo|2026-11-25 14:00|12|200.0|ACTIVE",
        "C012|I002|Judo|2026-12-16 10:00|15|200.0|ACTIVE",
        "C013|I002|Judo|2026-12-23 14:00|12|200.0|CANCELLED",
        "C014|I003|Taekwondo|2026-11-19 10:00|20|175.0|ACTIVE",
        "C015|I003|Taekwondo|2026-11-26 16:00|15|175.0|CANCELLED",
        "C016|I003|Taekwondo|2026-12-17 10:00|15|175.0|ACTIVE",
        "C017|I003|Taekwondo|2026-12-24 16:00|20|175.0|ACTIVE",
        "C018|I004|MMA|2026-11-20 10:00|12|220.0|ACTIVE",
        "C019|I004|MMA|2026-11-27 19:00|10|220.0|ACTIVE",
        "C020|I004|MMA|2026-12-04 19:00|12|220.0|ACTIVE",
        "C021|I004|MMA|2026-12-18 10:00|15|220.0|ACTIVE",
        "C022|I004|MMA|2026-12-29 19:00|10|220.0|CANCELLED",
        "C023|I005|Muay Thai|2026-11-21 10:00|15|180.0|ACTIVE",
        "C024|I005|Muay Thai|2026-11-28 17:00|20|180.0|ACTIVE",
        "C025|I005|Muay Thai|2026-12-19 10:00|15|180.0|ACTIVE",
        "C026|I005|Muay Thai|2026-12-30 17:00|20|180.0|CANCELLED"
    );

    // IssueID|InstructorID|LocationOrItem|Description|Status|ReportedDate
    private static final List<String> DEFAULT_ISSUES = Arrays.asList(
        "FI001|I001|Mat Room A|Torn training mats|PENDING|2026-11-20",
        "FI002|I002|Hall 2|Air conditioner not cooling|IN_PROGRESS|2026-11-21",
        "FI003|I004|Gym Lights|Broken ceiling light|RESOLVED|2026-11-15",
        "FI004|I003|Mat Room B|Damaged floor tiles|PENDING|2026-11-22",
        "FI005|I001|Main Hall|Water leakage|IN_PROGRESS|2026-11-23",
        "FI006|I005|Changing Room A|Broken shower tap|PENDING|2026-11-24",
        "FI007|I002|Equipment Store|Broken storage cabinet|IN_PROGRESS|2026-11-25",
        "FI008|I004|Hall 1|Faulty power socket|PENDING|2026-11-26",
        "FI009|I003|Mat Room A|Loose wall mirror|IN_PROGRESS|2026-11-27",
        "FI010|I005|Main Entrance|Broken door lock|RESOLVED|2026-11-18",
        "FI011|I001|Changing Room B|Clogged floor drain|PENDING|2026-11-28",
        "FI012|I002|Hall 2|Flickering exit sign|IN_PROGRESS|2026-11-29",
        "FI013|I004|Mat Room B|Cracked ventilation grille|PENDING|2026-11-30",
        "FI014|I003|Reception Area|Malfunctioning intercom|RESOLVED|2026-11-19",
        "FI015|I005|Main Hall|Worn-out padding on pillar|PENDING|2026-12-01"
    );

    // RatingID|StudentID|InstructorID|ClassID|Score|Comment
    private static final List<String> DEFAULT_RATINGS = Arrays.asList(
        "R001|S001|I001|C001|5|Very clear teaching",
        "R002|S002|I002|C002|4|Good class",
        "R003|S003|I003|C003|5|Excellent",
        "R004|S004|I004|C004|4|Tough but fun",
        "R005|S005|I005|C005|5|Great energy",
        "R006|S002|I001|C001|4|Good basics",
        "R007|S006|I001|C006|5|Patient instructor",
        "R008|S003|I001|C006|3|Pace a bit fast",
        "R009|S007|I001|C007|4|Good kata practice",
        "R010|S004|I001|C007|5|Very motivating",
        "R011|S001|I002|C002|5|Great throws",
        "R012|S008|I002|C010|4|Clear demonstrations",
        "R013|S005|I002|C010|2|Class started late",
        "R014|S009|I002|C011|4|Helpful feedback",
        "R015|S003|I002|C011|5|Loved the drills",
        "R016|S004|I003|C003|4|Fun and energetic",
        "R017|S010|I003|C003|5|Great kicking drills",
        "R018|S006|I003|C014|3|Class too crowded",
        "R019|S002|I003|C014|4|Good warm-up",
        "R020|S007|I003|C014|5|Very supportive",
        "R021|S005|I004|C004|5|Great sparring tips",
        "R022|S001|I004|C018|3|Very tiring session",
        "R023|S008|I004|C018|4|Good technique focus",
        "R024|S009|I004|C019|5|Excellent coaching",
        "R025|S003|I004|C019|2|Hard for beginners",
        "R026|S010|I004|C020|4|Clear instructions",
        "R027|S006|I004|C020|5|Best class so far",
        "R028|S007|I005|C005|4|Good workout",
        "R029|S002|I005|C023|5|Strong technique tips",
        "R030|S008|I005|C023|3|Too much cardio",
        "R031|S010|I005|C024|4|Friendly instructor",
        "R032|S004|I005|C024|5|Will join again"
    );

    // format: AttendanceID|ClassID|StudentID|Date|Status
    private static final List<String> DEFAULT_ATTENDANCE = Arrays.asList(
        "AT001|C001|S001|2026-11-25|Present",
        "AT002|C001|S002|2026-11-25|Present",
        "AT003|C001|S003|2026-11-25|Absent",
        "AT004|C001|S004|2026-11-25|Late",
        "AT005|C001|S005|2026-11-25|Present",
        "AT006|C002|S001|2026-11-26|Present",
        "AT007|C002|S002|2026-11-26|Absent",
        "AT008|C002|S003|2026-11-26|Present",
        "AT009|C002|S004|2026-11-26|Present",
        "AT010|C002|S005|2026-11-26|Late",
        "AT011|C001|S001|2026-11-27|Late",
        "AT012|C001|S002|2026-11-27|Present",
        "AT013|C001|S003|2026-11-27|Present",
        "AT014|C001|S004|2026-11-27|Absent",
        "AT015|C001|S005|2026-11-27|Present",
        "AT016|C002|S001|2026-11-28|Present",
        "AT017|C002|S002|2026-11-28|Late",
        "AT018|C002|S003|2026-11-28|Absent",
        "AT019|C002|S004|2026-11-28|Present",
        "AT020|C002|S005|2026-11-28|Present"
    );

    // format: BookingID|StudentID|ClassID|BookingDate|Status
    private static final List<String> DEFAULT_BOOKINGS = Arrays.asList(
        "B001|S001|C001|2025-01-05|BOOKED",
        "B002|S002|C002|2025-02-10|BOOKED",
        "B003|S003|C003|2025-03-03|BOOKED",
        "B004|S004|C004|2025-04-15|BOOKED",
        "B005|S005|C005|2025-05-07|BOOKED",
        "B006|S001|C001|2025-06-12|BOOKED",
        "B007|S002|C002|2025-07-08|BOOKED",
        "B008|S003|C003|2025-08-19|CANCELLED",
        "B009|S004|C004|2025-09-02|BOOKED",
        "B010|S005|C005|2025-10-10|BOOKED",
        "B011|S001|C001|2025-11-14|BOOKED",
        "B012|S002|C002|2025-12-04|BOOKED",
        "B013|S003|C003|2026-01-03|BOOKED",
        "B014|S004|C004|2026-01-18|BOOKED",
        "B015|S005|C005|2026-02-09|BOOKED",
        "B016|S001|C001|2026-02-20|BOOKED",
        "B017|S002|C002|2026-03-10|BOOKED",
        "B018|S003|C003|2026-04-02|CANCELLED",
        "B019|S004|C004|2026-04-21|BOOKED",
        "B020|S005|C005|2026-05-12|BOOKED",
        "B021|S001|C001|2026-06-05|BOOKED",
        "B022|S002|C002|2026-07-15|BOOKED",
        "B023|S003|C003|2026-08-17|BOOKED",
        "B024|S004|C004|2026-09-08|BOOKED",
        "B025|S005|C005|2026-10-01|BOOKED",
        "B026|S001|C001|2026-10-22|BOOKED",
        "B027|S002|C002|2026-10-28|BOOKED",
        "B028|S003|C003|2026-11-12|CANCELLED",
        "B029|S004|C004|2026-11-28|BOOKED",
        "B030|S005|C005|2026-12-02|BOOKED"
    );

    // format: EquipmentID|Name|Category|Quantity|Condition
    private static final List<String> DEFAULT_EQUIPMENT = Arrays.asList(
        "E001|Training Mat|Training Equipment|20|Good",
        "E002|Punching Bag|Training Equipment|8|Good",
        "E003|Boxing Gloves|Protective Equipment|15|Good",
        "E004|Hand Wraps|Protective Equipment|30|Good",
        "E005|Karate Uniform|Uniform|25|Good",
        "E006|Taekwondo Uniform|Uniform|18|Good",
        "E007|Focus Mitts|Training Equipment|12|Good",
        "E008|Kick Shield|Training Equipment|10|Good",
        "E009|Head Guard|Protective Equipment|14|Good",
        "E010|Shin Guards|Protective Equipment|16|Good",
        "E011|Chest Protector|Protective Equipment|10|Good",
        "E012|Mouth Guard|Protective Equipment|20|Good",
        "E013|Training Cones|Training Equipment|40|Good",
        "E014|Skipping Rope|Training Equipment|22|Good",
        "E015|Dumbbell Set|Fitness Equipment|6|Good",
        "E016|Exercise Bench|Fitness Equipment|4|Good",
        "E017|First Aid Kit|Safety Equipment|5|Good",
        "E018|Water Dispenser|Facility Equipment|3|Good",
        "E019|Cleaning Mop|Cleaning Equipment|7|Good",
        "E020|Storage Rack|Facility Equipment|5|Good"
    );

    // Call once at program start. Only creates files that do not exist yet,
    // so existing data is never overwritten.
    public static void init() {
        try {
            Path dataDir = Paths.get(DATA_DIR);
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }

            Path users = Paths.get(USERS_FILE);
            if (!Files.exists(users)) {
                Files.write(users, DEFAULT_USERS);
            }

            Path payments = Paths.get(PAYMENTS_FILE);
            if (!Files.exists(payments)) {
                Files.write(payments, DEFAULT_PAYMENTS);
            }

            Path classes = Paths.get(CLASSES_FILE);
            if (!Files.exists(classes)) {
                Files.write(classes, DEFAULT_CLASSES);
            }

            Path issues = Paths.get(ISSUES_FILE);
            if (!Files.exists(issues)) {
                Files.write(issues, DEFAULT_ISSUES);
            }

            Path ratings = Paths.get(RATINGS_FILE);
            if (!Files.exists(ratings)) {
                Files.write(ratings, DEFAULT_RATINGS);
            }

            Path attendance = Paths.get(ATTENDANCE_FILE);
            if (!Files.exists(attendance)) {
                Files.write(attendance, DEFAULT_ATTENDANCE);
            }

            Path bookings = Paths.get(BOOKINGS_FILE);
            if (!Files.exists(bookings)) {
                Files.write(bookings, DEFAULT_BOOKINGS);
            }

            Path equipment = Paths.get(EQUIPMENT_FILE);
            if (!Files.exists(equipment)) {
                Files.write(equipment, DEFAULT_EQUIPMENT);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize data files: " + e.getMessage(), e);
        }
    }
}