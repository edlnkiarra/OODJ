package service;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import model.*;
public class FacilitiesService {
    private static final String EQUIPMENT_FILE = "data/equipment.txt";
    private static final String ISSUE_FILE = "data/facility_issues.txt";
    // stock status (worked out from the quantity, never saved in the file)
    public static final String IN_STOCK = "In Stock";
    public static final String LOW_STOCK = "Low Stock";
    public static final String OUT_OF_STOCK = "Out of Stock";
    public static final int LOW_STOCK_LIMIT = 5;   // 1 to 5 units = Low Stock

    // facility issue status (must match the combo box items exactly)
    public static final String PENDING = "PENDING";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String RESOLVED = "RESOLVED";

    // ================= Equipment Inventory Management =================

    public List<Equipment> getAllEquipment() {
        List<Equipment> list = new ArrayList<>();
        for (String line : readLines(EQUIPMENT_FILE)) {
            Equipment e = parseEquipment(line);
            if (e != null) {
                list.add(e);
            }
        }
        return list;
    }

    public List<Equipment> searchEquipment(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Equipment> result = new ArrayList<>();
        for (Equipment e : getAllEquipment()) {
            if (k.isEmpty()
                    || e.getEquipmentId().toLowerCase().contains(k)
                    || e.getName().toLowerCase().contains(k)
                    || e.getCategory().toLowerCase().contains(k)) {
                result.add(e);
            }
        }
        return result;
    }

    /** Adds new equipment and returns the generated ID. */
    public String addEquipment(String name, String category, String quantityText, String condition) {
        checkText(name, "Name");
        checkText(category, "Category");
        int quantity = parseQuantity(quantityText);

        List<Equipment> list = getAllEquipment();
        for (Equipment e : list) {
            if (e.getName().equalsIgnoreCase(name.trim())) {
                throw new IllegalArgumentException("\"" + name.trim() + "\" already exists ("
                        + e.getEquipmentId() + "). Update its quantity instead.");
            }
        }
        String newId = generateEquipmentId(list);
        list.add(new Equipment(newId, clean(name), clean(category), quantity, clean(condition)));
        saveEquipment(list);
        return newId;
    }

    public void updateEquipment(String equipmentId, String name, String category,
                                String quantityText, String condition) {
        checkText(name, "Name");
        checkText(category, "Category");
        int quantity = parseQuantity(quantityText);

        List<Equipment> list = getAllEquipment();
        Equipment target = findEquipmentIn(list, equipmentId);
        target.setName(clean(name));
        target.setCategory(clean(category));
        target.setStockQuantity(quantity);
        target.setCondition(clean(condition));
        saveEquipment(list);
    }

    public void deleteEquipment(String equipmentId) {
        List<Equipment> list = getAllEquipment();
        list.remove(findEquipmentIn(list, equipmentId));
        saveEquipment(list);
    }

    // ================= Facility Problem Management =================

    public List<FacilityIssue> getAllIssues() {
        List<FacilityIssue> list = new ArrayList<>();
        for (String line : readLines(ISSUE_FILE)) {
            FacilityIssue i = parseIssue(line);
            if (i != null) {
                list.add(i);
            }
        }
        return list;
    }

    /** status is "All" or one of PENDING / IN PROGRESS / RESOLVED. */
    public List<FacilityIssue> searchIssues(String keyword, String status) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<FacilityIssue> result = new ArrayList<>();
        for (FacilityIssue i : getAllIssues()) {
            boolean keywordOk = k.isEmpty()
                    || i.getIssueId().toLowerCase().contains(k)
                    || i.getId().toLowerCase().contains(k)              // instructor ID
                    || i.getLocationOrItem().toLowerCase().contains(k)
                    || i.getDescription().toLowerCase().contains(k)
                    || i.getReportedDate().toLowerCase().contains(k);
            boolean statusOk = status == null || status.equalsIgnoreCase("All")
                    || i.getStatus().equalsIgnoreCase(status);
            if (keywordOk && statusOk) {
                result.add(i);
            }
        }
        return result;
    }

    public void updateIssueStatus(String issueId, String newStatus) {
        List<FacilityIssue> list = getAllIssues();
        FacilityIssue target = null;
        for (FacilityIssue i : list) {
            if (i.getIssueId().equalsIgnoreCase(issueId)) {
                target = i;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Facility issue " + issueId + " not found.");
        }
        if (target.getStatus().equalsIgnoreCase(RESOLVED)) {
            throw new IllegalArgumentException("Issue " + issueId + " is already resolved and cannot be changed.");
        }
        if (target.getStatus().equalsIgnoreCase(newStatus)) {
            throw new IllegalArgumentException("Issue " + issueId + " is already " + newStatus + ".");
        }
        target.setStatus(newStatus);
        saveIssues(list);
    }

    // ================= Equipment Inventory Stock Report =================

    /** In Stock / Low Stock / Out of Stock, worked out from the quantity. */
    public String getStockStatus(Equipment e) {
        if (e.getStockQuantity() == 0) {
            return OUT_OF_STOCK;
        } else if (e.getStockQuantity() <= LOW_STOCK_LIMIT) {
            return LOW_STOCK;
        }
        return IN_STOCK;
    }

    /** Filter by equipment ID or name, and by stock status ("All", "In Stock", "Low Stock", "Out of Stock"). */
    public List<Equipment> getStockReport(String keyword, String status) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Equipment> result = new ArrayList<>();
        for (Equipment e : getAllEquipment()) {
            boolean keywordOk = k.isEmpty()
                    || e.getEquipmentId().toLowerCase().contains(k)
                    || e.getName().toLowerCase().contains(k);
            boolean statusOk = status == null || status.equalsIgnoreCase("All")
                    || getStockStatus(e).equalsIgnoreCase(status);
            if (keywordOk && statusOk) {
                result.add(e);
            }
        }
        return result;
    }

    public int totalUnits(List<Equipment> list) {
        int total = 0;
        for (Equipment e : list) {
            total += e.getStockQuantity();
        }
        return total;
    }

    public int countByStatus(List<Equipment> list, String status) {
        int count = 0;
        for (Equipment e : list) {
            if (getStockStatus(e).equals(status)) {
                count++;
            }
        }
        return count;
    }

    // ================= reading a line from the files =================

    // EQ001|Tatami Mat|Training Equipment|40|Good
    private Equipment parseEquipment(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 5) {
            return null;
        }
        try {
            return new Equipment(p[0].trim(), p[1].trim(), p[2].trim(),
                    Integer.parseInt(p[3].trim()), p[4].trim());
        } catch (NumberFormatException ex) {
            return null;   // skip a broken line
        }
    }

    // FI001|INS001|Dojo 1 mats|Mat is torn|PENDING|2026-12-04
    private FacilityIssue parseIssue(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) {
            return null;
        }
        return new FacilityIssue(p[0].trim(), p[1].trim(), p[2].trim(),
                p[3].trim(), p[4].trim(), p[5].trim());
    }

    // ================= small helpers =================

    private Equipment findEquipmentIn(List<Equipment> list, String equipmentId) {
        for (Equipment e : list) {
            if (e.getEquipmentId().equalsIgnoreCase(equipmentId)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Equipment " + equipmentId + " not found.");
    }

    private String generateEquipmentId(List<Equipment> list) {
        int max = 0;
        for (Equipment e : list) {
            try {
                max = Math.max(max, Integer.parseInt(e.getEquipmentId().replaceAll("\\D", "")));
            } catch (NumberFormatException ignored) {
                // ID with no number in it, skip
            }
        }
        return String.format("EQ%03d", max + 1);
    }

    private void checkText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
    }

    private int parseQuantity(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value < 0) {
                throw new IllegalArgumentException("Quantity cannot be negative.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Quantity must be a whole number.");
        }
    }

    // "|" separates the fields in the file, so it cannot be inside the text
    private String clean(String s) {
        return s == null ? "" : s.replace("|", "/").replace("\n", " ").trim();
    }

    private void saveEquipment(List<Equipment> list) {
        List<String> lines = new ArrayList<>();
        for (Equipment e : list) {
            lines.add(e.toFileString());
        }
        writeLines(EQUIPMENT_FILE, lines);
    }

    private void saveIssues(List<FacilityIssue> list) {
        List<String> lines = new ArrayList<>();
        for (FacilityIssue i : list) {
            lines.add(i.toFileString());
        }
        writeLines(ISSUE_FILE, lines);
    }

    private List<String> readLines(String fileName) {
        List<String> lines = new ArrayList<>();
        File file = new File(fileName);
        
        System.out.println("File location: " + file.getAbsolutePath());
        System.out.println("File exists: " + file.exists());
        
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Could not read " + fileName + ": " + ex.getMessage());
        }
        return lines;
    }

    private void writeLines(String fileName, List<String> lines) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            for (String line : lines) {
                pw.println(line);
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Could not save " + fileName + ": " + ex.getMessage());
        }
    }
}
