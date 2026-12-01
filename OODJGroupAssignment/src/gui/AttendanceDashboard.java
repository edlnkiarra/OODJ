
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import model.Attendance;
import service.AttendanceService;

public class AttendanceDashboard extends JFrame {

    private AttendanceService attendanceService;

    private JTextField txtAttendanceId;
    private JTextField txtClassId;
    private JTextField txtStudentId;
    private JTextField txtDate;

    private JComboBox<String> cmbStatus;
    private JComboBox<String> cmbSearchBy;
    private JTextField txtSearchKeyword;

    private JTable attendanceTable;
    private DefaultTableModel tableModel;

    public AttendanceDashboard() {

        attendanceService = new AttendanceService();

        setTitle("Attendance Officer Dashboard");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createDashboard();
        loadAttendance();
    }

    private void createDashboard() {

        setLayout(new BorderLayout(10, 10));

        // HEADER
        JLabel title = new JLabel(
            "ATTENDANCE OFFICER DASHBOARD",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // INPUT PANEL
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        inputPanel.setBorder(
            BorderFactory.createTitledBorder("Record Attendance")
        );

        txtAttendanceId = new JTextField();
        txtClassId = new JTextField();
        txtStudentId = new JTextField();
        txtDate = new JTextField();

        cmbStatus = new JComboBox<>(
            new String[]{"Present", "Absent", "Late"}
        );

        inputPanel.add(new JLabel("Attendance ID:"));
        inputPanel.add(txtAttendanceId);

        inputPanel.add(new JLabel("Class ID:"));
        inputPanel.add(txtClassId);

        inputPanel.add(new JLabel("Student ID:"));
        inputPanel.add(txtStudentId);

        inputPanel.add(new JLabel("Date (yyyy-MM-dd):"));
        inputPanel.add(txtDate);

        inputPanel.add(new JLabel("Status:"));
        inputPanel.add(cmbStatus);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        JButton btnRecord = new JButton("Record Attendance");
        JButton btnRecordFromBooking =
        new JButton("Record from Booking");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnUpdate = new JButton("Update Status");
        JButton btnSummary = new JButton("Attendance Summary");
        JButton btnClear = new JButton("Clear");
        JButton btnRegistered = new JButton("View Registered Students");

        buttonPanel.add(btnRecord);
        buttonPanel.add(btnRecordFromBooking);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnSummary);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnRegistered);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        cmbSearchBy = new JComboBox<>(
            new String[]{
                "Student ID",
                "Class ID",
                "Date",
                "Instructor ID",
                "Discipline"
            }
        );

        txtSearchKeyword = new JTextField(15);
        
        // SEARCH PANEL
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        searchPanel.setBorder(
            BorderFactory.createTitledBorder("Search Attendance Records")
        );

        JButton btnSearchRecords = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");

        searchPanel.add(new JLabel("Search By:"));
        searchPanel.add(cmbSearchBy);
        searchPanel.add(txtSearchKeyword);
        searchPanel.add(btnSearchRecords);
        searchPanel.add(btnShowAll);

        // HEADER PANEL
        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(topPanel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // ATTENDANCE TABLE
        tableModel = new DefaultTableModel(
            new String[]{
                "Attendance ID",
                "Class ID",
                "Student ID",
                "Student Name",
                "Instructor Name",
                "Discipline",
                "Date",
                "Status"
            }, 0
        );

        attendanceTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);

        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Attendance Records")
        );

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS
        btnRecord.addActionListener(e -> recordAttendance());

        btnRefresh.addActionListener(e -> loadAttendance());

        btnUpdate.addActionListener(e -> updateAttendance());

        btnSummary.addActionListener(e -> showSummary());

        btnClear.addActionListener(e -> clearFields());
        
        btnSearchRecords.addActionListener(e -> searchRecords());

        btnShowAll.addActionListener(e -> {
            txtSearchKeyword.setText("");
            loadAttendance();
        });
        
        btnRegistered.addActionListener(e -> viewRegisteredStudents());
        
        btnRecordFromBooking.addActionListener(e -> recordFromBooking());
    }

    // RECORD ATTENDANCE
    private void recordAttendance() {

        boolean success = attendanceService.recordAttendance(
            txtAttendanceId.getText().trim(),
            txtClassId.getText().trim(),
            txtStudentId.getText().trim(),
            txtDate.getText().trim(),
            cmbStatus.getSelectedItem().toString()
        );

        if (success) {

            JOptionPane.showMessageDialog(
                this,
                "Attendance recorded successfully!"
            );

            loadAttendance();
            clearFields();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Invalid information or duplicate attendance!"
            );
        }
    }

    // LOAD ALL RECORDS
    private void loadAttendance() {

        tableModel.setRowCount(0);

        List<Attendance> records =
            attendanceService.getAllAttendance();

        for (Attendance a : records) {

            String studentName =
                attendanceService.getUserName(a.getId());

            String instructorId =
                attendanceService.getInstructorId(a.getClassId());

            String instructorName =
                attendanceService.getUserName(instructorId);

            String discipline =
                attendanceService.getDiscipline(a.getClassId());

            tableModel.addRow(new Object[]{
                a.getAttendanceId(),
                a.getClassId(),
                a.getId(),
                studentName,
                instructorName,
                discipline,
                a.getDate(),
                a.getStatus()
            });
        }
    }

    // SEARCH ATTENDANCE RECORDS
    private void searchRecords() {

        String searchType = cmbSearchBy.getSelectedItem().toString();
        String keyword = txtSearchKeyword.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter a search keyword."
            );
            return;
        }

        List<Attendance> records = new ArrayList<>();

        switch (searchType) {

            case "Student ID":
                records = attendanceService.searchByStudent(keyword);
                break;

            case "Class ID":
                records = attendanceService.searchByClass(keyword);
                break;

            case "Date":
                records = attendanceService.searchByDate(keyword);
                break;

            case "Instructor ID":
                records = attendanceService.searchByInstructor(keyword);
                break;

            case "Discipline":
                records = attendanceService.searchByDiscipline(keyword);
                break;
        }

        tableModel.setRowCount(0);

        for (Attendance a : records) {

            String studentName =
                attendanceService.getUserName(a.getId());

            String instructorId =
                attendanceService.getInstructorId(a.getClassId());

            String instructorName =
                attendanceService.getUserName(instructorId);

            String discipline =
                attendanceService.getDiscipline(a.getClassId());

            tableModel.addRow(new Object[]{
                a.getAttendanceId(),
                a.getClassId(),
                a.getId(),
                studentName,
                instructorName,
                discipline,
                a.getDate(),
                a.getStatus()
            });
        }

        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "No attendance records found."
            );
        }
    }

    // UPDATE ATTENDANCE STATUS
    private void updateAttendance() {

        int selectedRow = attendanceTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select an attendance record."
            );
            return;
        }

        String attendanceId =
            tableModel.getValueAt(selectedRow, 0).toString();

        String newStatus = cmbStatus.getSelectedItem().toString();

        boolean success = attendanceService.updateAttendance(
            attendanceId, newStatus
        );

        if (success) {

            JOptionPane.showMessageDialog(
                this, "Attendance updated successfully!"
            );

            loadAttendance();

        } else {

            JOptionPane.showMessageDialog(
                this, "Unable to update attendance."
            );
        }
    }

    
    // ATTENDANCE SUMMARY
    private void showSummary() {

        String[] options = {
            "Student Report",
            "Class Report",
            "Date Report"
        };

        int choice = JOptionPane.showOptionDialog(
            this,
            "Choose attendance report type:",
            "Attendance Summary",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == -1) {
            return;
        }

        String reportType;
        String keyword;

        int present;
        int absent;
        int late;
        double percentage;

        if (choice == 0) {

            reportType = "Student ID";

            keyword = JOptionPane.showInputDialog(
                this, "Enter Student ID:"
            );

            if (keyword == null || keyword.trim().isEmpty()) {
                return;
            }

            keyword = keyword.trim();

            present = attendanceService.countByStudentStatus(
                keyword, "Present"
            );

            absent = attendanceService.countByStudentStatus(
                keyword, "Absent"
            );

            late = attendanceService.countByStudentStatus(
                keyword, "Late"
            );

            percentage = attendanceService
                .getStudentAttendancePercentage(keyword);

        } else if (choice == 1) {

            reportType = "Class ID";

            keyword = JOptionPane.showInputDialog(
                this, "Enter Class ID:"
            );

            if (keyword == null || keyword.trim().isEmpty()) {
            return;
            }

            keyword = keyword.trim();

            present = attendanceService.countByClassStatus(
                keyword, "Present"
            );

            absent = attendanceService.countByClassStatus(
                keyword, "Absent"
            );

            late = attendanceService.countByClassStatus(
                keyword, "Late"
            );

            percentage = attendanceService
                .getClassAttendancePercentage(keyword);

        } else {

            reportType = "Date";

            keyword = JOptionPane.showInputDialog(
                this, "Enter Date (yyyy-MM-dd):"
            );

            if (keyword == null || keyword.trim().isEmpty()) {
                return;
            }

            keyword = keyword.trim();

            present = attendanceService.countByDateStatus(
                keyword, "Present"
            );

            absent = attendanceService.countByDateStatus(
                keyword, "Absent"
            );

            late = attendanceService.countByDateStatus(
                keyword, "Late"
            );

            percentage = attendanceService
                .getDateAttendancePercentage(keyword);
        }

        int total = present + absent + late;

        if (total == 0) {
            JOptionPane.showMessageDialog(
                this,
                "No attendance records found for " + keyword
            );
            return;
        }

        String displayName = keyword;

        if (choice == 0) {
            displayName = keyword + " - "
                + attendanceService.getUserName(keyword);
        }

        if (choice == 1) {
            displayName = keyword + " - "
                + attendanceService.getDiscipline(keyword);
        }

        String message =
            "ATTENDANCE REPORT\n\n"
            + reportType + ": " + displayName + "\n\n"
            + "Total Attendance: " + total + "\n"
            + "Present: " + present + "\n"
            + "Absent: " + absent + "\n"
            + "Late: " + late + "\n"
            + String.format(
                "Attendance Percentage: %.2f%%",
                percentage
            );

        JOptionPane.showMessageDialog(
            this,
            message,
            "Attendance Report",
            JOptionPane.INFORMATION_MESSAGE
        );
    }


    // CLEAR INPUT FIELDS
    private void clearFields() {

        txtAttendanceId.setText("");
        txtClassId.setText("");
        txtStudentId.setText("");
        txtDate.setText("");

        cmbStatus.setSelectedIndex(0);
    }
    
    // VIEW REGISTERED STUDENTS
    private void viewRegisteredStudents() {

        String classId = JOptionPane.showInputDialog(
            this, "Enter Class ID:"
        );

        if (classId == null || classId.trim().isEmpty()) {
            return;
        }

        classId = classId.trim();
    
        List<model.Booking> bookings =
            attendanceService.getRegisteredStudents(classId);

        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No registered students found for " + classId
            );
            return;
        }

        String[] columns = {
            "Booking ID",
            "Student ID",
            "Student Name",
            "Class ID",
            "Booking Date",
            "Booking Status"
        };

        DefaultTableModel registeredModel =
            new DefaultTableModel(columns, 0);

        for (model.Booking b : bookings) {

            String studentName =
                attendanceService.getUserName(b.getId());

            registeredModel.addRow(new Object[]{
                b.getBookingId(),
                b.getId(),
                studentName,
                b.getClassId(),
                b.getBookingDate(),
                b.getStatus()
            });
        }

        JTable registeredTable = new JTable(registeredModel);

        JScrollPane scrollPane = new JScrollPane(registeredTable);

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "Registered Students - " + classId,
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    
    // RECORD ATTENDANCE FROM CLASS BOOKINGS
    private void recordFromBooking() {

        String classId = JOptionPane.showInputDialog(
            this, "Enter Class ID:"
        );

        if (classId == null || classId.trim().isEmpty()) {
            return;
        }

        classId = classId.trim();

        List<model.Booking> bookings =
            attendanceService.getRegisteredStudents(classId);

        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No registered students found for " + classId
            );
            return;
        }

        // Prepare student selection with names
        String[] students = new String[bookings.size()];

        for (int i = 0; i < bookings.size(); i++) {

            String studentId = bookings.get(i).getId();

            String studentName =
                attendanceService.getUserName(studentId);

            students[i] = studentId + " - " + studentName;
        }

        String selectedStudent = (String) JOptionPane.showInputDialog(
            this,
            "Select Student:",
            "Select Registered Student",
            JOptionPane.QUESTION_MESSAGE,
            null,
            students,
            students[0]
        );

        if (selectedStudent == null) {
            return;
        }

        String studentId = selectedStudent.split(" - ", 2)[0];

        // Enter attendance date
        String date = JOptionPane.showInputDialog(
            this, "Enter Attendance Date (yyyy-MM-dd):"
        );

        if (date == null || date.trim().isEmpty()) {
            return;
        }

        date = date.trim();

        // Select attendance status
        String[] statuses = {"Present", "Absent", "Late"};

        String status = (String) JOptionPane.showInputDialog(
            this,
            "Select Attendance Status:",
            "Attendance Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            statuses[0]
        );

        if (status == null) {
            return;
        }

        boolean success =
            attendanceService.recordBookedStudentAttendance(
                classId,
                studentId,
                date,
                status
            );

        if (success) {

            JOptionPane.showMessageDialog(
                this,
                "Attendance recorded successfully!\n\n"
                + "Class ID: " + classId + "\n"
                + "Student ID: " + studentId + "\n"
                + "Date: " + date + "\n"
                + "Status: " + status
            );

            loadAttendance();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Unable to record attendance.\n"
                + "Please check the date or duplicate record."
            );
        }
    }

    
    public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        new AttendanceDashboard().setVisible(true);
    });
    }
}
