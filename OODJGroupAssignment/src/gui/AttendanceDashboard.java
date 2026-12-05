package gui;

import java.awt.event.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Attendance;
import model.Booking;
import service.AttendanceService;

/**
 * Attendance Officer Dashboard. The visual components and layouts are generated
 * by NetBeans GUI Builder and are editable in the Design tab.
 */
public class AttendanceDashboard extends javax.swing.JFrame {

    private final AttendanceService attendanceService = new AttendanceService();

    public AttendanceDashboard() {
        initComponents();
        setTitle("Self Defence Academy - Attendance Officer");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        configureTables();
        tblClasses.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadRegisteredStudents();
        });
        refreshAll();
    }

    //GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtClassSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnShowAll = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClasses = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblBookings = new javax.swing.JTable();
        btnBook = new javax.swing.JButton();
        btnReschedule = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblUnpaid = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        cmbMethod = new javax.swing.JComboBox<>();
        btnPay = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        txtPaymentSearch = new javax.swing.JTextField();
        btnFilter = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblPayments = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblRateable = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        cmbScore = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtComment = new javax.swing.JTextField();
        btnRate = new javax.swing.JButton();
        jScrollPane6 = new javax.swing.JScrollPane();
        tblSummary = new javax.swing.JTable();
        btnLogout = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setBorder(javax.swing.BorderFactory.createCompoundBorder());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setText("Search (class / discipline / instructor): ");

        txtClassSearch.addActionListener(this::txtClassSearchActionPerformed);

        btnSearch.setText("Search");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        btnShowAll.setText("Show All");
        btnShowAll.addActionListener(this::btnShowAllActionPerformed);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createTitledBorder("Available Classes"));

        tblClasses.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Attendance ID", "Class ID", "Student ID", "Student Name", "Fee (RM)", "Seats Left"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tblClasses.setGridColor(new java.awt.Color(204, 204, 204));
        jScrollPane1.setViewportView(tblClasses);

        jScrollPane2.setBorder(javax.swing.BorderFactory.createTitledBorder("Registered Students"));

        tblBookings.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Booking ID", "Class ID", "Student ID", "Student Name", "Booked On", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblBookings);

        btnBook.setText("Record Attendance");
        btnBook.addActionListener(this::btnBookActionPerformed);

        btnReschedule.setText("Record All Registered");
        btnReschedule.addActionListener(this::btnRescheduleActionPerformed);

        btnCancel.setText("Update Status");
        btnCancel.addActionListener(this::btnCancelActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnBook)
                        .addGap(53, 53, 53)
                        .addComponent(btnReschedule)
                        .addGap(64, 64, 64)
                        .addComponent(btnCancel))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(txtClassSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(49, 49, 49)
                            .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(48, 48, 48)
                            .addComponent(btnShowAll))
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 707, Short.MAX_VALUE)
                        .addComponent(jScrollPane2)))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtClassSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch)
                    .addComponent(btnShowAll))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBook)
                    .addComponent(btnReschedule)
                    .addComponent(btnCancel))
                .addGap(30, 30, 30))
        );

        jTabbedPane1.addTab("Manage Attendance", jPanel1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jScrollPane3.setBorder(javax.swing.BorderFactory.createTitledBorder("All Attendance Records"));

        tblUnpaid.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Attendance ID", "Class ID", "Student ID", "Student Name", "Date", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblUnpaid);

        jLabel2.setText("Search By: ");

        cmbMethod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Student ID", "Class ID", "Date", "Instructor ID", "Discipline" }));

        btnPay.setText("Search");
        btnPay.addActionListener(this::btnPayActionPerformed);

        jLabel3.setText("Search Keyword: ");

        btnFilter.setText("Show All");
        btnFilter.addActionListener(this::btnFilterActionPerformed);

        btnClear.setText("Clear");
        btnClear.addActionListener(this::btnClearActionPerformed);

        jScrollPane4.setBorder(javax.swing.BorderFactory.createTitledBorder("Search Results"));

        tblPayments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Attendance ID", "Class ID", "Student ID", "Student Name", "Date", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane4.setViewportView(tblPayments);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 694, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 694, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(18, 18, 18)
                        .addComponent(cmbMethod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(80, 80, 80)
                        .addComponent(btnPay))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(txtPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(67, 67, 67)
                        .addComponent(btnFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35)
                        .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(33, 33, 33))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbMethod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPay))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFilter)
                    .addComponent(btnClear))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Attendance Records", jPanel2);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jScrollPane5.setBorder(javax.swing.BorderFactory.createTitledBorder("Attendance Details"));

        tblRateable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Attendance ID", "Class ID", "Student ID", "Student Name", "Date", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane5.setViewportView(tblRateable);

        jLabel4.setText("Report By: ");

        cmbScore.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Student ID", "Class ID" }));

        jLabel5.setText("Value: ");

        btnRate.setText("Generate Report");
        btnRate.addActionListener(this::btnRateActionPerformed);

        jScrollPane6.setBorder(javax.swing.BorderFactory.createTitledBorder("Attendance Summary"));

        tblSummary.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Status", "Total", "Percentage"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane6.setViewportView(tblSummary);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 693, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 693, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18)
                        .addComponent(cmbScore, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(50, 50, 50)
                        .addComponent(jLabel5)
                        .addGap(18, 18, 18)
                        .addComponent(txtComment, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(63, 63, 63)
                        .addComponent(btnRate)))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbScore, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(txtComment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRate))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(58, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Attendance Report", jPanel3);

        btnLogout.setText("Logout");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 756, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnLogout)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void configureTables() {
        setModel(tblClasses, new String[]{"Attendance ID", "Class ID", "Student ID", "Student Name", "Fee (RM)", "Seats Left"});
        setModel(tblBookings, new String[]{"Booking ID", "Class ID", "Student ID", "Student Name", "Booked On", "Booking Status"});
        setModel(tblUnpaid, new String[]{"Attendance ID", "Class ID", "Student ID", "Student Name", "Date", "Status"});
        setModel(tblPayments, new String[]{"Attendance ID", "Class ID", "Student ID", "Student Name", "Date", "Status"});
        setModel(tblRateable, new String[]{"Attendance ID", "Class ID", "Student ID", "Student Name", "Date", "Status"});
        setModel(tblSummary, new String[]{"Attendance Status", "Total Classes", "Percentage"});
        cmbMethod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Student ID", "Class ID", "Date", "Instructor ID", "Discipline"}));
        cmbScore.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Student ID", "Class ID"}));
        for (JTable table : new JTable[]{tblClasses, tblBookings, tblUnpaid, tblPayments, tblRateable, tblSummary}) {
            table.setDefaultEditor(Object.class, null);
        }
    }

    private void setModel(JTable table, String[] columns) {
        table.setModel(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
    }

    private DefaultTableModel model(JTable table) { return (DefaultTableModel) table.getModel(); }

    private void refreshAll() {
        loadClasses();
        loadAttendance();
        loadRegisteredStudents();
    }

    private void loadClasses() {
        DefaultTableModel m = model(tblClasses);
        m.setRowCount(0);
        Path file = Paths.get("data/classes.txt");
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file)) {
                String[] d = line.split("\\|", -1);
                if (d.length >= 7 && d[6].equalsIgnoreCase("ACTIVE")) {
                    String instructor = attendanceService.getUserName(d[1]);
                    int booked = attendanceService.getRegisteredStudents(d[0]).size();
                    int seatsLeft = Math.max(0, parseInt(d[4]) - booked);
                    m.addRow(new Object[]{d[0], d[2], instructor, d[3], d[5], seatsLeft});
                }
            }
        } catch (IOException ex) { showError("Unable to read classes.txt: " + ex.getMessage()); }
    }

    private int parseInt(String value) {
        try { return Integer.parseInt(value); } catch (NumberFormatException ex) { return 0; }
    }

    private void loadRegisteredStudents() {
        DefaultTableModel m = model(tblBookings);
        m.setRowCount(0);
        int row = tblClasses.getSelectedRow();
        if (row < 0) return;
        String classId = String.valueOf(model(tblClasses).getValueAt(row, 0));
        for (Booking b : attendanceService.getRegisteredStudents(classId)) {
            m.addRow(new Object[]{b.getBookingId(), b.getClassId(), b.getId(),
                attendanceService.getUserName(b.getId()), b.getBookingDate(), b.getStatus()});
        }
    }

    private void loadAttendance() {
        showAttendanceIn(tblUnpaid, attendanceService.getAllAttendance());
        showAttendanceIn(tblPayments, attendanceService.getAllAttendance());
    }

    private void showAttendanceIn(JTable table, List<Attendance> records) {
        DefaultTableModel m = model(table);
        m.setRowCount(0);
        for (Attendance a : records) {
            m.addRow(new Object[]{a.getAttendanceId(), a.getClassId(), a.getId(),
                attendanceService.getUserName(a.getId()), a.getDate(), a.getStatus()});
        }
    }

    private void recordSelectedStudent() {
        int row = tblBookings.getSelectedRow();
        if (row < 0) { showError("Select a registered student first."); return; }
        String classId = String.valueOf(model(tblBookings).getValueAt(row, 1));
        String studentId = String.valueOf(model(tblBookings).getValueAt(row, 2));
        String date = JOptionPane.showInputDialog(this, "Attendance date (yyyy-MM-dd):", LocalDate.now().toString());
        if (date == null) return;
        String[] statuses = {"Present", "Absent", "Late"};
        String status = (String) JOptionPane.showInputDialog(this, "Select attendance status:",
                "Record Attendance", JOptionPane.QUESTION_MESSAGE, null, statuses, statuses[0]);
        if (status == null) return;
        if (attendanceService.recordBookedStudentAttendance(classId, studentId, date.trim(), status)) {
            JOptionPane.showMessageDialog(this, "Attendance recorded successfully.");
            loadAttendance();
        } else showError("Could not record attendance. Check date, booking, and duplicate records.");
    }

    private void recordAllRegistered() {
        int row = tblClasses.getSelectedRow();
        if (row < 0) { showError("Select a class first."); return; }
        String classId = String.valueOf(model(tblClasses).getValueAt(row, 0));
        List<Booking> bookings = attendanceService.getRegisteredStudents(classId);
        if (bookings.isEmpty()) { showError("There are no active bookings for this class."); return; }
        String date = JOptionPane.showInputDialog(this, "Attendance date (yyyy-MM-dd):", LocalDate.now().toString());
        if (date == null) return;
        String[] statuses = {"Present", "Absent", "Late"};
        int saved = 0;
        for (Booking b : bookings) {
            String status = (String) JOptionPane.showInputDialog(this,
                "Status for " + attendanceService.getUserName(b.getId()) + " (" + b.getId() + "):",
                "Record Class Attendance", JOptionPane.QUESTION_MESSAGE, null, statuses, statuses[0]);
            if (status != null && attendanceService.recordBookedStudentAttendance(classId, b.getId(), date.trim(), status)) saved++;
        }
        JOptionPane.showMessageDialog(this, saved + " attendance record(s) saved.");
        loadAttendance();
    }

    private void updateSelectedAttendance() {
        int row = tblUnpaid.getSelectedRow();
        if (row < 0) { showError("Select an attendance record in the All Attendance Records table first."); return; }
        String id = String.valueOf(model(tblUnpaid).getValueAt(row, 0));
        String[] statuses = {"Present", "Absent", "Late"};
        String status = (String) JOptionPane.showInputDialog(this, "New status:", "Update Attendance",
                JOptionPane.QUESTION_MESSAGE, null, statuses, String.valueOf(model(tblUnpaid).getValueAt(row, 5)));
        if (status == null) return;
        if (attendanceService.updateAttendance(id, status)) {
            JOptionPane.showMessageDialog(this, "Attendance updated.");
            loadAttendance();
        } else showError("Unable to update attendance.");
    }

    private void searchAttendance() {
        String key = txtPaymentSearch.getText().trim();
        if (key.isEmpty()) { showError("Enter a search keyword."); return; }
        String by = String.valueOf(cmbMethod.getSelectedItem());
        List<Attendance> found;
        switch (by) {
            case "Student ID": found = attendanceService.searchByStudent(key); break;
            case "Class ID": found = attendanceService.searchByClass(key); break;
            case "Date": found = attendanceService.searchByDate(key); break;
            case "Instructor ID": found = attendanceService.searchByInstructor(key); break;
            default: found = attendanceService.searchByDiscipline(key); break;
        }
        showAttendanceIn(tblPayments, found);
        if (found.isEmpty()) JOptionPane.showMessageDialog(this, "No matching attendance records found.");
    }

    private void generateReport() {
        String key = txtComment.getText().trim();
        if (key.isEmpty()) { showError("Enter a Student ID or Class ID."); return; }
        List<Attendance> found;
        String type = String.valueOf(cmbScore.getSelectedItem());
        if ("Student ID".equals(type)) found = attendanceService.searchByStudent(key);
        else if ("Class ID".equals(type)) found = attendanceService.searchByClass(key);
        else found = attendanceService.searchByDate(key);
        DefaultTableModel detail = model(tblRateable);
        detail.setRowCount(0);
        for (Attendance a : found) {
            detail.addRow(new Object[]{a.getAttendanceId(), a.getClassId(), a.getId(),
                attendanceService.getUserName(a.getId()), a.getDate(), a.getStatus()});
        }

        DefaultTableModel summary = model(tblSummary);
        summary.setRowCount(0);
        int total = found.size();
        int present = 0;
        int absent = 0;
        int late = 0;
        for (Attendance a : found) {
            if (a.getStatus().equalsIgnoreCase("Present")) present++;
            else if (a.getStatus().equalsIgnoreCase("Absent")) absent++;
            else if (a.getStatus().equalsIgnoreCase("Late")) late++;
        }

        summary.addRow(new Object[]{"Present (Attended)", present,
            String.format(Locale.US, "%.1f%%", total == 0 ? 0 : present * 100.0 / total)});
        summary.addRow(new Object[]{"Absent", absent,
            String.format(Locale.US, "%.1f%%", total == 0 ? 0 : absent * 100.0 / total)});
        summary.addRow(new Object[]{"Late", late,
            String.format(Locale.US, "%.1f%%", total == 0 ? 0 : late * 100.0 / total)});
        summary.addRow(new Object[]{"Total Classes", total, "100.0%"});

        if (found.isEmpty()) JOptionPane.showMessageDialog(this, "No records found for this report.");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Attendance Officer", JOptionPane.WARNING_MESSAGE);
    }

    private void txtClassSearchActionPerformed(java.awt.event.ActionEvent evt) {
        filterClasses();
    }
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) { filterClasses(); }
    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) { txtClassSearch.setText(""); loadClasses(); }
    private void btnBookActionPerformed(java.awt.event.ActionEvent evt) { recordSelectedStudent(); }
    private void btnRescheduleActionPerformed(java.awt.event.ActionEvent evt) { recordAllRegistered(); }
    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) { updateSelectedAttendance(); }
    private void btnFilterActionPerformed(java.awt.event.ActionEvent evt) { txtPaymentSearch.setText(""); loadAttendance(); }
    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) { txtPaymentSearch.setText(""); loadAttendance(); }
    private void btnPayActionPerformed(java.awt.event.ActionEvent evt) { searchAttendance(); }
    private void btnRateActionPerformed(java.awt.event.ActionEvent evt) { generateReport(); }
    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) { new LoginFrame().setVisible(true); dispose(); }
    }

    private void filterClasses() {
        String key = txtClassSearch.getText().trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) { loadClasses(); return; }
        DefaultTableModel m = model(tblClasses);
        m.setRowCount(0);
        Path file = Paths.get("data/classes.txt");
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file)) {
                String[] d = line.split("\\|", -1);
                if (d.length >= 7 && d[6].equalsIgnoreCase("ACTIVE")) {
                    String instructor = attendanceService.getUserName(d[1]);
                    String haystack = (d[0] + " " + d[2] + " " + instructor + " " + d[3]).toLowerCase(Locale.ROOT);
                    if (haystack.contains(key)) m.addRow(new Object[]{d[0], d[2], instructor, d[3], d[5], Math.max(0, parseInt(d[4]) - attendanceService.getRegisteredStudents(d[0]).size())});
                }
            }
        } catch (IOException ex) { showError("Unable to search classes: " + ex.getMessage()); }
    }

    private void btnLogoutActionPerformedLegacy(java.awt.event.ActionEvent evt) { }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBook;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPay;
    private javax.swing.JButton btnRate;
    private javax.swing.JButton btnReschedule;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnShowAll;
    private javax.swing.JComboBox<String> cmbMethod;
    private javax.swing.JComboBox<String> cmbScore;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable tblBookings;
    private javax.swing.JTable tblClasses;
    private javax.swing.JTable tblPayments;
    private javax.swing.JTable tblRateable;
    private javax.swing.JTable tblSummary;
    private javax.swing.JTable tblUnpaid;
    private javax.swing.JTextField txtClassSearch;
    private javax.swing.JTextField txtComment;
    private javax.swing.JTextField txtPaymentSearch;
    // End of variables declaration//GEN-END:variables
}
