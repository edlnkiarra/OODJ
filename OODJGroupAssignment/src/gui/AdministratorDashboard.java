/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package gui;

import java.awt.GridLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.*;
import service.AdministratorService;

public class AdministratorDashboard extends javax.swing.JFrame {

    /**
     * Creates new form AdministratorDashboard
     */
    private AdministratorService service = new AdministratorService();
    private Administrator admin;
    private DefaultTableModel staffModel;
    private DefaultTableModel studentModel;
    private DefaultTableModel paymentModel;
    private DefaultTableModel logModel;
    
    public AdministratorDashboard(Administrator admin) {
        this.admin = admin;
        initComponents();
        
        setLocationRelativeTo(null);
        setTitle("Administrator Dashboard - " + admin.getName());
        lblTitle.setText("ADMINISTRATOR DASHBOARD - " + admin.getName());
        // tab titles (you can delete these 4 lines if you typed the titles in the designer)
        tabMain.setTitleAt(0, "Manage Staff");
        tabMain.setTitleAt(1, "Manage Students");
        tabMain.setTitleAt(2, "Payment Records");
        tabMain.setTitleAt(3, "Activity Log");

        // activity log: tell the service who is logged in, and write the LOGIN line
        service.setActor(admin);
        service.logActivity("LOGIN", "-", "Logged in");
        // also write LOGOUT when the window is closed with the X button
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                service.logActivity("LOGOUT", "-", "Closed the window");
            }
        });

        setupTables();
        loadMethodList();
        
        loadStaff();
        loadStudents();
        loadPayments();
        loadLog();
        
        // ================= AUTO SEARCH =================

        // Staff
        addAutoSearch(txtStaffSearch, this::loadStaff);
        cmbStaffRole.addActionListener(e -> loadStaff());

        // Students
        addAutoSearch(txtStudentSearch, this::loadStudents);

        // Payment Records
        addAutoSearch(txtPaymentSearch, this::loadPayments);
        cmbPaymentMethod.addActionListener(e -> loadPayments());

        // Activity Log
        addAutoSearch(txtLogSearch, this::loadLog);
        cmbLogAction.addActionListener(e -> loadLog());

        // Date fields: apply when Enter is pressed
        txtPaymentFrom.addActionListener(e -> loadPayments());
        txtPaymentTo.addActionListener(e -> loadPayments());

        txtLogFrom.addActionListener(e -> loadLog());
        txtLogTo.addActionListener(e -> loadLog());
    }
    
    // ================= setup =================

    // a table that cannot be edited by typing in the cells
    private DefaultTableModel createModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
    
    // Initialize table models using column names configured in NetBeans Design
    private void setupTables() {
        staffModel = createModel(getColumnNames(tblStaff));
        tblStaff.setModel(staffModel);

        studentModel = createModel(getColumnNames(tblStudent));
        tblStudent.setModel(studentModel);

        paymentModel = createModel(getColumnNames(tblPayment));
        tblPayment.setModel(paymentModel);

        logModel = createModel(getColumnNames(tblLog));
        tblLog.setModel(logModel);

        tblLog.getColumnModel().getColumn(1).setPreferredWidth(60);
        tblLog.getColumnModel().getColumn(5).setPreferredWidth(320);

        JTable[] tables = {tblStaff, tblStudent, tblPayment, tblLog};

        for (JTable table : tables) {
            table.setRowHeight(24);
            table.setAutoCreateRowSorter(true);
        }
    }

    private String[] getColumnNames(JTable table) {
        int count = table.getColumnModel().getColumnCount();
        String[] columns = new String[count];

        for (int i = 0; i < count; i++) {
            columns[i] = table.getColumnName(i);
        }

        return columns;
    }
    
    private void addAutoSearch(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }    

    // reload the table when a tab is opened, so changes from other roles are shown
    private void reloadCurrentTab() {
        if (staffModel == null) {
            return;     // the window is still being created
        }
        int tab = tabMain.getSelectedIndex();
        if (tab == 0) {
            loadStaff();
        } else if (tab == 1) {
            loadStudents();
        } else if (tab == 2) {
            loadMethodList();
            loadPayments();
        } else {
            loadLog();
        }
    }

    // ================= load tables =================

    // the role chosen in the combo box (null = "All")
    private Role getSelectedStaffRole() {
        String selected = cmbStaffRole.getSelectedItem().toString();
        if (selected.equals("All")) {
            return null;
        }
        return Role.fromString(selected);
    }

    private void loadStaff() {
        try {
            List<Staff> list = service.searchStaff(txtStaffSearch.getText(), getSelectedStaffRole());
            staffModel.setRowCount(0);
            for (Staff s : list) {
                String special = "-";
                String rating = "-";
                if (s instanceof Instructor) {
                    special = ((Instructor) s).getSpecialization();
                    rating = String.format("%.2f", service.getInstructorAverageRating(s.getId()));
                }
                staffModel.addRow(new Object[]{s.getId(), s.getName(), s.getEmail(), s.getRole(),
                    s.getSalary(), special, rating});
            }
            lblStaffTotal.setText("Total Staff: " + list.size());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadStudents() {
        try {
            List<Student> list = service.searchStudents(txtStudentSearch.getText());
            studentModel.setRowCount(0);
            for (Student s : list) {
                studentModel.addRow(new Object[]{s.getId(), s.getName(), s.getEmail(), s.getMartialArt()});
            }
            lblStudentTotal.setText("Total Students: " + list.size());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // fill the method combo box with the methods that exist in payments.txt
    private void loadMethodList() {
        Object selected = cmbPaymentMethod.getSelectedItem();
        cmbPaymentMethod.removeAllItems();
        cmbPaymentMethod.addItem("All");
        for (String m : service.getPaymentMethods()) {
            cmbPaymentMethod.addItem(m);
        }
        if (selected != null) {
            cmbPaymentMethod.setSelectedItem(selected);
        }
    }

    private void loadPayments() {
        try {
            String method = (String) cmbPaymentMethod.getSelectedItem();
            if (method == null || method.equals("All")) {
                method = null;
            }
            List<Payment> list = service.searchPayments(txtPaymentSearch.getText(), method,
                    txtPaymentFrom.getText(), txtPaymentTo.getText());
            paymentModel.setRowCount(0);
            for (String[] r : service.toPaymentRows(list)) {
                paymentModel.addRow(r);
            }
            lblPaymentRecords.setText("Records: " + list.size());
            lblPaymentTotal.setText("Total: RM " + service.getTotalAmount(list));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    
    // ================= activity log =================

    private void loadLog() {
        try {
            String action = cmbLogAction.getSelectedItem().toString();
            if (action.equals("All")) {
                action = null;
            }
            List<String[]> rows = service.searchActivities(txtLogSearch.getText(), action,
                    txtLogFrom.getText(), txtLogTo.getText());
            logModel.setRowCount(0);
            for (String[] r : rows) {
                logModel.addRow(r);
            }
            lblLogRecords.setText("Records: " + rows.size());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    
    private void deleteLogRow() {
        int selectedRow = tblLog.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select an activity log record first.");
            return;
        }

        // Convert selected row in case the table is sorted
        int modelRow = tblLog.convertRowIndexToModel(selectedRow);

        String time = logModel.getValueAt(modelRow, 0).toString();
        String adminId = logModel.getValueAt(modelRow, 1).toString();
        String adminName = logModel.getValueAt(modelRow, 2).toString();
        String action = logModel.getValueAt(modelRow, 3).toString();
        String target = logModel.getValueAt(modelRow, 4).toString();
        String details = logModel.getValueAt(modelRow, 5).toString();

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this activity log record?",
                "Delete Activity Log",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer == JOptionPane.YES_OPTION) {
            try {
                service.deleteActivity(
                        time, adminId, adminName, action, target, details
                );

                loadLog();

                JOptionPane.showMessageDialog(this,
                        "Activity log record deleted successfully.");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void clearAllLogs() {

        if (logModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "There are no activity log records to clear.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete ALL activity log records?\n"
                + "This action cannot be undone.",
                "Clear All Activity Logs",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer == JOptionPane.YES_OPTION) {
            try {
                service.clearAllActivities();

                loadLog();

                JOptionPane.showMessageDialog(this,
                        "All activity log records have been cleared.");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    // ================= small helpers =================

    // the selected row of a table, or -1 (with a message) if nothing is selected
    private int getSelectedRow(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
        }
        return row;
    }

    // one input form (label + field pairs) shown inside a message box
    private JPanel createForm(String[] labels, JComponent[] fields) {
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            form.add(fields[i]);
        }
        return form;
    }

    // ================= staff =================

    private void addStaff() {
        showStaffForm(null, Role.INSTRUCTOR, new String[]{"", "", "", ""});
    }

    private void updateStaff() {
        int row = getSelectedRow(tblStaff);
        if (row < 0) return;
        String special = tblStaff.getValueAt(row, 5).toString();
        showStaffForm(tblStaff.getValueAt(row, 0).toString(), (Role) tblStaff.getValueAt(row, 3), new String[]{
            tblStaff.getValueAt(row, 1).toString(),   // name
            tblStaff.getValueAt(row, 2).toString(),   // email
            tblStaff.getValueAt(row, 4).toString(),   // salary
            special.equals("-") ? "" : special        // specialization
        });
    }

    // id == null means Add, otherwise Update. old = first values of the boxes
    private void showStaffForm(String id, Role oldRole, String[] old) {
        JComboBox<Role> cmbRole = new JComboBox<>(new Role[]{Role.INSTRUCTOR, Role.FACILITIES_OFFICER, Role.ATTENDANCE_OFFICER, Role.MANAGER});
        JTextField txtName = new JTextField(old[0], 20);
        JTextField txtEmail = new JTextField(old[1], 20);
        JPasswordField txtPassword = new JPasswordField(20);
        JPasswordField txtConfirm = new JPasswordField(20);
        JTextField txtSalary = new JTextField(old[2], 20);
        JComboBox<String> cmbSpecial = new JComboBox<>(AdministratorService.DISCIPLINES);
        cmbSpecial.setSelectedItem(old[3]);

        // names are only used by the automatic tests
        cmbRole.setName("role");
        txtName.setName("name");
        txtEmail.setName("email");
        txtPassword.setName("password");
        txtConfirm.setName("confirm");
        txtSalary.setName("salary");
        cmbSpecial.setName("specialization");

        cmbRole.setSelectedItem(oldRole);
        if (id != null) {
            cmbRole.setEnabled(false);     // the role cannot be changed after the account is created
        }
        // the specialization is only for instructors
        cmbRole.addActionListener(e -> cmbSpecial.setEnabled(cmbRole.getSelectedItem() == Role.INSTRUCTOR));
        cmbSpecial.setEnabled(oldRole == Role.INSTRUCTOR);

        String passwordLabel = (id == null) ? "Password:" : "New password (empty = keep):";
        JPanel form = createForm(
                new String[]{"Role:", "Name:", "Email (login):", passwordLabel, "Confirm password:", "Salary (RM):", "Specialization:"},
                new JComponent[]{cmbRole, txtName, txtEmail, txtPassword, txtConfirm, txtSalary, cmbSpecial});

        // keep asking until the input is valid or the user presses Cancel
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, id == null ? "Add Staff" : "Update Staff " + id,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            try {
                String password = new String(txtPassword.getPassword());
                if (!password.equals(new String(txtConfirm.getPassword()))) {
                    JOptionPane.showMessageDialog(this, "Password and confirm password are not the same.");
                    continue;
                }
                double salary;
                try {
                    salary = Double.parseDouble(txtSalary.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Salary must be a number.");
                    continue;
                }
                Object art = cmbSpecial.getSelectedItem();
                String special = (cmbRole.getSelectedItem() == Role.INSTRUCTOR && art != null) ? art.toString() : "";
                if (id == null) {
                    service.addStaff((Role) cmbRole.getSelectedItem(), txtName.getText(), txtEmail.getText(),
                            password, salary, special);
                } else {
                    service.updateStaff(id, txtName.getText(), txtEmail.getText(), password, salary, special);
                }
                loadStaff();
                return;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
                return;
            }
        }
    }

    private void deleteStaff() {
        int row = getSelectedRow(tblStaff);
        if (row < 0) return;
        String id = tblStaff.getValueAt(row, 0).toString();
        String message = "Delete " + id + " - " + tblStaff.getValueAt(row, 1) + "?";
        if (tblStaff.getValueAt(row, 3) == Role.INSTRUCTOR) {
            int classes = service.countClasses(id);
            if (classes > 0) {
                message += "\nWarning: this instructor teaches " + classes + " class(es).";
            }
        }
        int answer = JOptionPane.showConfirmDialog(this, message, "Delete Staff", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                service.deleteStaff(id);
                loadStaff();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    // ================= students =================

    private void addStudent() {
        showStudentForm(null, new String[]{"", "", ""});
    }

    private void updateStudent() {
        int row = getSelectedRow(tblStudent);
        if (row < 0) return;
        showStudentForm(tblStudent.getValueAt(row, 0).toString(), new String[]{
            tblStudent.getValueAt(row, 1).toString(),   // name
            tblStudent.getValueAt(row, 2).toString(),   // email
            tblStudent.getValueAt(row, 3).toString()    // martial art
        });
    }

    // id == null means Add, otherwise Update
    private void showStudentForm(String id, String[] old) {
        JTextField txtName = new JTextField(old[0], 20);
        JTextField txtEmail = new JTextField(old[1], 20);
        JPasswordField txtPassword = new JPasswordField(20);
        JPasswordField txtConfirm = new JPasswordField(20);
        JComboBox<String> cmbArt = new JComboBox<>(AdministratorService.DISCIPLINES);
        cmbArt.setSelectedItem(old[2]);

        // names are only used by the automatic tests
        txtName.setName("name");
        txtEmail.setName("email");
        txtPassword.setName("password");
        txtConfirm.setName("confirm");
        cmbArt.setName("martialArt");

        String passwordLabel = (id == null) ? "Password:" : "New password (empty = keep):";
        JPanel form = createForm(
                new String[]{"Name:", "Email (login):", passwordLabel, "Confirm password:", "Martial art:"},
                new JComponent[]{txtName, txtEmail, txtPassword, txtConfirm, cmbArt});

        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, id == null ? "Add Student" : "Update Student " + id,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            try {
                String password = new String(txtPassword.getPassword());
                if (!password.equals(new String(txtConfirm.getPassword()))) {
                    JOptionPane.showMessageDialog(this, "Password and confirm password are not the same.");
                    continue;
                }
                Object art = cmbArt.getSelectedItem();
                String martialArt = (art == null) ? "" : art.toString();
                if (id == null) {
                    service.addStudent(txtName.getText(), txtEmail.getText(), password, martialArt);
                } else {
                    service.updateStudent(id, txtName.getText(), txtEmail.getText(), password, martialArt);
                }
                loadStudents();
                return;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
                return;
            }
        }
    }

    private void deleteStudent() {
        int row = getSelectedRow(tblStudent);
        if (row < 0) return;
        String id = tblStudent.getValueAt(row, 0).toString();
        String message = "Delete " + id + " - " + tblStudent.getValueAt(row, 1) + "?";
        int bookings = service.countBookings(id);
        int payments = service.countPayments(id);
        if (bookings + payments > 0) {
            message += "\nThis student has " + bookings + " booking(s) and " + payments
                    + " payment(s). Active bookings will be cancelled; the payment records are kept.";
        }
        int answer = JOptionPane.showConfirmDialog(this, message, "Delete Student", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                service.deleteStudent(id);
                loadStudents();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    // ================= logout =================
    
    private void logout() {
        service.logActivity("LOGOUT", "-", "Logged out");
        new LoginFrame().setVisible(true);
        this.dispose();
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        tabMain = new javax.swing.JTabbedPane();
        pnlStaff = new javax.swing.JPanel();
        lblStaffSearch = new javax.swing.JLabel();
        txtStaffSearch = new javax.swing.JTextField();
        lblStaffRole = new javax.swing.JLabel();
        cmbStaffRole = new javax.swing.JComboBox<>();
        btnStaffSearch = new javax.swing.JButton();
        btnStaffReset = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblStaff = new javax.swing.JTable();
        btnStaffAdd = new javax.swing.JButton();
        btnStaffUpdate = new javax.swing.JButton();
        btnStaffDelete = new javax.swing.JButton();
        lblStaffTotal = new javax.swing.JLabel();
        pnlStudent = new javax.swing.JPanel();
        lblStudentSearch = new javax.swing.JLabel();
        txtStudentSearch = new javax.swing.JTextField();
        btnStudentSearch = new javax.swing.JButton();
        btnStudentReset = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblStudent = new javax.swing.JTable();
        btnStudentAdd = new javax.swing.JButton();
        btnStudentUpdate = new javax.swing.JButton();
        btnStudentDelete = new javax.swing.JButton();
        lblStudentTotal = new javax.swing.JLabel();
        pnlPayment = new javax.swing.JPanel();
        lblPaymentSearch = new javax.swing.JLabel();
        txtPaymentSearch = new javax.swing.JTextField();
        lblPaymentMethod = new javax.swing.JLabel();
        cmbPaymentMethod = new javax.swing.JComboBox<>();
        lblPaymentFrom = new javax.swing.JLabel();
        txtPaymentFrom = new javax.swing.JTextField();
        lblPaymentTo = new javax.swing.JLabel();
        txtPaymentTo = new javax.swing.JTextField();
        btnPaymentSearch = new javax.swing.JButton();
        btnPaymentReset = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblPayment = new javax.swing.JTable();
        lblPaymentRecords = new javax.swing.JLabel();
        lblPaymentTotal = new javax.swing.JLabel();
        pnlLog = new javax.swing.JPanel();
        lblLogSearch = new javax.swing.JLabel();
        txtLogSearch = new javax.swing.JTextField();
        lblLogAction = new javax.swing.JLabel();
        cmbLogAction = new javax.swing.JComboBox<>();
        lblLogFrom = new javax.swing.JLabel();
        txtLogFrom = new javax.swing.JTextField();
        lblLogTo = new javax.swing.JLabel();
        txtLogTo = new javax.swing.JTextField();
        btnLogSearch = new javax.swing.JButton();
        btnLogReset = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblLog = new javax.swing.JTable();
        lblLogRecords = new javax.swing.JLabel();
        btnLogDelete = new javax.swing.JButton();
        btnLogClearAll = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("ADMINISTRATOR DASHBOARD");

        tabMain.addChangeListener(this::tabMainStateChanged);

        lblStaffSearch.setText("Search:");

        lblStaffRole.setText("Role:");

        cmbStaffRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Manager", "Instructor", "Facilities Officer", "Attendance Officer" }));

        btnStaffSearch.setText("Search");
        btnStaffSearch.addActionListener(this::btnStaffSearchActionPerformed);

        btnStaffReset.setText("Reset");
        btnStaffReset.addActionListener(this::btnStaffResetActionPerformed);

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Staff ID", "Name", "Email ", "Role", "Salary", "Specialization", "Rating"
            }
        ));
        jScrollPane1.setViewportView(tblStaff);

        btnStaffAdd.setText("Add");
        btnStaffAdd.addActionListener(this::btnStaffAddActionPerformed);

        btnStaffUpdate.setText("Update");
        btnStaffUpdate.addActionListener(this::btnStaffUpdateActionPerformed);

        btnStaffDelete.setText("Delete");
        btnStaffDelete.addActionListener(this::btnStaffDeleteActionPerformed);

        lblStaffTotal.setText("Total Staff: 0");

        javax.swing.GroupLayout pnlStaffLayout = new javax.swing.GroupLayout(pnlStaff);
        pnlStaff.setLayout(pnlStaffLayout);
        pnlStaffLayout.setHorizontalGroup(
            pnlStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStaffLayout.createSequentialGroup()
                .addGroup(pnlStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlStaffLayout.createSequentialGroup()
                        .addGap(225, 225, 225)
                        .addComponent(lblStaffSearch)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblStaffRole)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbStaffRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStaffReset))
                    .addGroup(pnlStaffLayout.createSequentialGroup()
                        .addGap(342, 342, 342)
                        .addComponent(btnStaffAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStaffUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStaffDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblStaffTotal)))
                .addContainerGap(180, Short.MAX_VALUE))
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        pnlStaffLayout.setVerticalGroup(
            pnlStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStaffLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStaffRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStaffSearch)
                    .addComponent(btnStaffReset)
                    .addComponent(lblStaffRole)
                    .addComponent(lblStaffSearch))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(pnlStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnStaffAdd)
                    .addComponent(btnStaffUpdate)
                    .addComponent(btnStaffDelete)
                    .addComponent(lblStaffTotal))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        tabMain.addTab("Manage Staff", pnlStaff);

        lblStudentSearch.setText("Search:");

        btnStudentSearch.setText("Search");
        btnStudentSearch.addActionListener(this::btnStudentSearchActionPerformed);

        btnStudentReset.setText("Reset");
        btnStudentReset.addActionListener(this::btnStudentResetActionPerformed);

        tblStudent.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Student ID", "Name", "Email", "Martial Art"
            }
        ));
        jScrollPane2.setViewportView(tblStudent);

        btnStudentAdd.setText("Add");
        btnStudentAdd.addActionListener(this::btnStudentAddActionPerformed);

        btnStudentUpdate.setText("Update");
        btnStudentUpdate.addActionListener(this::btnStudentUpdateActionPerformed);

        btnStudentDelete.setText("Delete");
        btnStudentDelete.addActionListener(this::btnStudentDeleteActionPerformed);

        lblStudentTotal.setText("Total Students: 0");

        javax.swing.GroupLayout pnlStudentLayout = new javax.swing.GroupLayout(pnlStudent);
        pnlStudent.setLayout(pnlStudentLayout);
        pnlStudentLayout.setHorizontalGroup(
            pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(pnlStudentLayout.createSequentialGroup()
                .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlStudentLayout.createSequentialGroup()
                        .addGap(304, 304, 304)
                        .addComponent(lblStudentSearch)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStudentReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlStudentLayout.createSequentialGroup()
                        .addGap(337, 337, 337)
                        .addComponent(btnStudentAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStudentUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStudentDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblStudentTotal)))
                .addContainerGap(271, Short.MAX_VALUE))
        );
        pnlStudentLayout.setVerticalGroup(
            pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStudentLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStudentSearch)
                    .addComponent(btnStudentSearch)
                    .addComponent(btnStudentReset))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnStudentAdd)
                    .addComponent(btnStudentUpdate)
                    .addComponent(btnStudentDelete)
                    .addComponent(lblStudentTotal))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        tabMain.addTab("Manage Students", pnlStudent);

        lblPaymentSearch.setText("Search:");

        lblPaymentMethod.setText("Method:");

        cmbPaymentMethod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All" }));

        lblPaymentFrom.setText("From (yyyy-MM-dd):");

        lblPaymentTo.setText("To:");

        btnPaymentSearch.setText("Search");
        btnPaymentSearch.addActionListener(this::btnPaymentSearchActionPerformed);

        btnPaymentReset.setText("Reset");
        btnPaymentReset.addActionListener(this::btnPaymentResetActionPerformed);

        tblPayment.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Payment ID", "Booking ID", "Student ID", "Student Name", "Class", "Amount", "Date", "Method"
            }
        ));
        jScrollPane3.setViewportView(tblPayment);

        lblPaymentRecords.setText("Records: 0");

        lblPaymentTotal.setText("Total: RM 0.0");

        javax.swing.GroupLayout pnlPaymentLayout = new javax.swing.GroupLayout(pnlPayment);
        pnlPayment.setLayout(pnlPaymentLayout);
        pnlPaymentLayout.setHorizontalGroup(
            pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3)
            .addGroup(pnlPaymentLayout.createSequentialGroup()
                .addGroup(pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPaymentLayout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addComponent(lblPaymentSearch)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPaymentMethod)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbPaymentMethod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPaymentFrom)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPaymentFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPaymentTo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPaymentTo, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPaymentReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlPaymentLayout.createSequentialGroup()
                        .addGap(425, 425, 425)
                        .addComponent(lblPaymentRecords)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblPaymentTotal)))
                .addContainerGap(41, Short.MAX_VALUE))
        );
        pnlPaymentLayout.setVerticalGroup(
            pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPaymentLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbPaymentMethod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPaymentMethod)
                    .addComponent(lblPaymentSearch)
                    .addComponent(lblPaymentFrom)
                    .addComponent(txtPaymentFrom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPaymentTo)
                    .addComponent(txtPaymentTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPaymentSearch)
                    .addComponent(btnPaymentReset))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPaymentTotal)
                    .addComponent(lblPaymentRecords))
                .addGap(41, 41, 41))
        );

        tabMain.addTab("Payment Records", pnlPayment);

        lblLogSearch.setText("Search:");

        lblLogAction.setText("Action:");

        cmbLogAction.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Login", "Logout", "Add", "Update", "Delete" }));

        lblLogFrom.setText("From (yyyy-MM-dd):");

        lblLogTo.setText("To:");

        btnLogSearch.setText("Search");
        btnLogSearch.addActionListener(this::btnLogSearchActionPerformed);

        btnLogReset.setText("Reset");
        btnLogReset.addActionListener(this::btnLogResetActionPerformed);

        tblLog.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Time", "Admin ID", "Admin Name", "Action", "Target", "Details"
            }
        ));
        jScrollPane4.setViewportView(tblLog);

        lblLogRecords.setText("Records: 0");

        btnLogDelete.setText("Delete");
        btnLogDelete.addActionListener(this::btnLogDeleteActionPerformed);

        btnLogClearAll.setText("Clear All");
        btnLogClearAll.addActionListener(this::btnLogClearAllActionPerformed);

        javax.swing.GroupLayout pnlLogLayout = new javax.swing.GroupLayout(pnlLog);
        pnlLog.setLayout(pnlLogLayout);
        pnlLogLayout.setHorizontalGroup(
            pnlLogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane4)
            .addGroup(pnlLogLayout.createSequentialGroup()
                .addGroup(pnlLogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlLogLayout.createSequentialGroup()
                        .addGap(80, 80, 80)
                        .addComponent(lblLogSearch)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtLogSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblLogAction, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbLogAction, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblLogFrom)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtLogFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblLogTo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtLogTo, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLogSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLogReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlLogLayout.createSequentialGroup()
                        .addGap(361, 361, 361)
                        .addComponent(btnLogDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLogClearAll, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblLogRecords)))
                .addContainerGap(42, Short.MAX_VALUE))
        );
        pnlLogLayout.setVerticalGroup(
            pnlLogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLogLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlLogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLogSearch)
                    .addComponent(txtLogSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLogAction)
                    .addComponent(cmbLogAction, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLogFrom)
                    .addComponent(txtLogFrom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLogTo)
                    .addComponent(txtLogTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLogSearch)
                    .addComponent(btnLogReset))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(pnlLogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLogRecords)
                    .addComponent(btnLogDelete)
                    .addComponent(btnLogClearAll))
                .addGap(0, 0, 0))
        );

        tabMain.addTab("Activity Log", pnlLog);

        btnLogout.setText("Logout");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tabMain, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnLogout)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabMain, javax.swing.GroupLayout.PREFERRED_SIZE, 628, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                .addComponent(btnLogout)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tabMainStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabMainStateChanged
        // TODO add your handling code here:
        reloadCurrentTab();
    }//GEN-LAST:event_tabMainStateChanged

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        logout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnLogResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogResetActionPerformed
        // TODO add your handling code here:
        txtLogSearch.setText("");
        txtLogFrom.setText("");
        txtLogTo.setText("");
        cmbLogAction.setSelectedIndex(0);
        loadLog();
    }//GEN-LAST:event_btnLogResetActionPerformed

    private void btnLogSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogSearchActionPerformed
        // TODO add your handling code here:
        loadLog();
    }//GEN-LAST:event_btnLogSearchActionPerformed

    private void btnPaymentResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentResetActionPerformed
        // TODO add your handling code here:
        txtPaymentSearch.setText("");
        txtPaymentFrom.setText("");
        txtPaymentTo.setText("");
        cmbPaymentMethod.setSelectedIndex(0);
        loadPayments();
    }//GEN-LAST:event_btnPaymentResetActionPerformed

    private void btnPaymentSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentSearchActionPerformed
        // TODO add your handling code here:
        loadPayments();
    }//GEN-LAST:event_btnPaymentSearchActionPerformed

    private void btnStudentDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentDeleteActionPerformed
        // TODO add your handling code here:
        deleteStudent();
    }//GEN-LAST:event_btnStudentDeleteActionPerformed

    private void btnStudentUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentUpdateActionPerformed
        // TODO add your handling code here:
        updateStudent();
    }//GEN-LAST:event_btnStudentUpdateActionPerformed

    private void btnStudentAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentAddActionPerformed
        // TODO add your handling code here:
        addStudent();
    }//GEN-LAST:event_btnStudentAddActionPerformed

    private void btnStudentResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentResetActionPerformed
        // TODO add your handling code here:
        txtStudentSearch.setText("");
        loadStudents();
    }//GEN-LAST:event_btnStudentResetActionPerformed

    private void btnStudentSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentSearchActionPerformed
        // TODO add your handling code here:
        loadStudents();
    }//GEN-LAST:event_btnStudentSearchActionPerformed

    private void btnStaffDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffDeleteActionPerformed
        // TODO add your handling code here:
        deleteStaff();
    }//GEN-LAST:event_btnStaffDeleteActionPerformed

    private void btnStaffUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffUpdateActionPerformed
        // TODO add your handling code here:
        updateStaff();
    }//GEN-LAST:event_btnStaffUpdateActionPerformed

    private void btnStaffAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffAddActionPerformed
        // TODO add your handling code here:
        addStaff();
    }//GEN-LAST:event_btnStaffAddActionPerformed

    private void btnStaffResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffResetActionPerformed
        // TODO add your handling code here:
        txtStaffSearch.setText("");
        cmbStaffRole.setSelectedIndex(0);
        loadStaff();
    }//GEN-LAST:event_btnStaffResetActionPerformed

    private void btnStaffSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffSearchActionPerformed
        // TODO add your handling code here:
        loadStaff();
    }//GEN-LAST:event_btnStaffSearchActionPerformed

    private void btnLogDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogDeleteActionPerformed
        // TODO add your handling code here:
        deleteLogRow();
    }//GEN-LAST:event_btnLogDeleteActionPerformed

    private void btnLogClearAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogClearAllActionPerformed
        // TODO add your handling code here:
        clearAllLogs();
    }//GEN-LAST:event_btnLogClearAllActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogClearAll;
    private javax.swing.JButton btnLogDelete;
    private javax.swing.JButton btnLogReset;
    private javax.swing.JButton btnLogSearch;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPaymentReset;
    private javax.swing.JButton btnPaymentSearch;
    private javax.swing.JButton btnStaffAdd;
    private javax.swing.JButton btnStaffDelete;
    private javax.swing.JButton btnStaffReset;
    private javax.swing.JButton btnStaffSearch;
    private javax.swing.JButton btnStaffUpdate;
    private javax.swing.JButton btnStudentAdd;
    private javax.swing.JButton btnStudentDelete;
    private javax.swing.JButton btnStudentReset;
    private javax.swing.JButton btnStudentSearch;
    private javax.swing.JButton btnStudentUpdate;
    private javax.swing.JComboBox<String> cmbLogAction;
    private javax.swing.JComboBox<String> cmbPaymentMethod;
    private javax.swing.JComboBox<String> cmbStaffRole;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblLogAction;
    private javax.swing.JLabel lblLogFrom;
    private javax.swing.JLabel lblLogRecords;
    private javax.swing.JLabel lblLogSearch;
    private javax.swing.JLabel lblLogTo;
    private javax.swing.JLabel lblPaymentFrom;
    private javax.swing.JLabel lblPaymentMethod;
    private javax.swing.JLabel lblPaymentRecords;
    private javax.swing.JLabel lblPaymentSearch;
    private javax.swing.JLabel lblPaymentTo;
    private javax.swing.JLabel lblPaymentTotal;
    private javax.swing.JLabel lblStaffRole;
    private javax.swing.JLabel lblStaffSearch;
    private javax.swing.JLabel lblStaffTotal;
    private javax.swing.JLabel lblStudentSearch;
    private javax.swing.JLabel lblStudentTotal;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlLog;
    private javax.swing.JPanel pnlPayment;
    private javax.swing.JPanel pnlStaff;
    private javax.swing.JPanel pnlStudent;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblLog;
    private javax.swing.JTable tblPayment;
    private javax.swing.JTable tblStaff;
    private javax.swing.JTable tblStudent;
    private javax.swing.JTextField txtLogFrom;
    private javax.swing.JTextField txtLogSearch;
    private javax.swing.JTextField txtLogTo;
    private javax.swing.JTextField txtPaymentFrom;
    private javax.swing.JTextField txtPaymentSearch;
    private javax.swing.JTextField txtPaymentTo;
    private javax.swing.JTextField txtStaffSearch;
    private javax.swing.JTextField txtStudentSearch;
    // End of variables declaration//GEN-END:variables
}