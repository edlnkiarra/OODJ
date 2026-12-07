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
import model.*;
import service.AdministratorService;

public class AdministratorDashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdministratorDashboard.class.getName());

    /**
     * Creates new form AdministratorDashboard
     */
    private AdministratorService service = new AdministratorService();
    private Administrator admin;
    private DefaultTableModel staffModel;
    private DefaultTableModel studentModel;
    private DefaultTableModel paymentModel;
    
    public AdministratorDashboard(Administrator admin) {
        this.admin = admin;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Administrator Dashboard - " + admin.getName());
        lblTitle.setText("ADMINISTRATOR DASHBOARD - " + admin.getName());
        // tab titles (you can delete these 3 lines if you typed the titles in the designer)
        tabMain.setTitleAt(0, "Manage Staff");
        tabMain.setTitleAt(1, "Manage Students");
        tabMain.setTitleAt(2, "Payment Records");
        setupTables();
        loadMethodList();
        loadStaff();
        loadStudents();
        loadPayments();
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

    // give each table (dragged from the Palette) its column names
    private void setupTables() {
        staffModel = createModel(new String[]{"ID", "Name", "Email", "Role", "Salary", "Specialization", "Rating"});
        tblStaff.setModel(staffModel);
        studentModel = createModel(new String[]{"ID", "Name", "Email", "Martial Art"});
        tblStudent.setModel(studentModel);
        paymentModel = createModel(new String[]{"Payment ID", "Booking ID", "Student ID", "Student Name", "Class", "Amount", "Date", "Method"});
        tblPayment.setModel(paymentModel);

        JTable[] tables = {tblStaff, tblStudent, tblPayment};
        for (JTable table : tables) {
            table.setRowHeight(24);
            table.setAutoCreateRowSorter(true);     // click a column title to sort
        }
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
        } else {
            loadMethodList();
            loadPayments();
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
                    rating = String.valueOf(((Instructor) s).getAverageRating());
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
        Object selected = cmbMethod.getSelectedItem();
        cmbMethod.removeAllItems();
        cmbMethod.addItem("All");
        for (String m : service.getPaymentMethods()) {
            cmbMethod.addItem(m);
        }
        if (selected != null) {
            cmbMethod.setSelectedItem(selected);
        }
    }

    private void loadPayments() {
        try {
            String method = (String) cmbMethod.getSelectedItem();
            if (method == null || method.equals("All")) {
                method = null;
            }
            List<Payment> list = service.searchPayments(txtPaymentSearch.getText(), method,
                    txtFrom.getText(), txtTo.getText());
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
                Object art = cmbSpecial.getEditor().getItem();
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
                Object art = cmbArt.getEditor().getItem();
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
                    + " payment(s). The payment records are kept.";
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
        jLabel1 = new javax.swing.JLabel();
        txtStaffSearch = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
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
        jLabel3 = new javax.swing.JLabel();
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
        jLabel4 = new javax.swing.JLabel();
        txtPaymentSearch = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cmbMethod = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        txtFrom = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtTo = new javax.swing.JTextField();
        btnPaymentSearch = new javax.swing.JButton();
        btnPaymentReset = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblPayment = new javax.swing.JTable();
        lblPaymentRecords = new javax.swing.JLabel();
        lblPaymentTotal = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("ADMINISTRATOR DASHBOARD");

        tabMain.addChangeListener(this::tabMainStateChanged);

        jLabel1.setText("Search:");

        txtStaffSearch.addActionListener(this::txtStaffSearchActionPerformed);

        jLabel2.setText("Role:");

        cmbStaffRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Manager", "Instructor", "Facilities Officer", "Attendance Officer" }));

        btnStaffSearch.setText("Search");
        btnStaffSearch.addActionListener(this::btnStaffSearchActionPerformed);

        btnStaffReset.setText("Reset");
        btnStaffReset.addActionListener(this::btnStaffResetActionPerformed);

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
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
                .addGap(214, 214, 214)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbStaffRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnStaffReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(222, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlStaffLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnStaffAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnStaffUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnStaffDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStaffTotal)
                .addGap(275, 275, 275))
            .addComponent(jScrollPane1)
        );
        pnlStaffLayout.setVerticalGroup(
            pnlStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStaffLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(cmbStaffRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStaffSearch)
                    .addComponent(btnStaffReset))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnStaffAdd)
                    .addComponent(btnStaffUpdate)
                    .addComponent(btnStaffDelete)
                    .addComponent(lblStaffTotal))
                .addContainerGap())
        );

        tabMain.addTab("Manage Staff", pnlStaff);

        jLabel3.setText("Search:");

        txtStudentSearch.addActionListener(this::txtStudentSearchActionPerformed);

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
                "Title 1", "Title 2", "Title 3", "Title 4"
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
            .addGroup(pnlStudentLayout.createSequentialGroup()
                .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlStudentLayout.createSequentialGroup()
                        .addGap(300, 300, 300)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStudentReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlStudentLayout.createSequentialGroup()
                        .addGap(243, 243, 243)
                        .addComponent(btnStudentAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStudentUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStudentDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblStudentTotal)))
                .addContainerGap(309, Short.MAX_VALUE))
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        pnlStudentLayout.setVerticalGroup(
            pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStudentLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStudentSearch)
                    .addComponent(btnStudentReset))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 537, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlStudentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnStudentAdd)
                    .addComponent(btnStudentUpdate)
                    .addComponent(btnStudentDelete)
                    .addComponent(lblStudentTotal))
                .addContainerGap())
        );

        tabMain.addTab("Manage Students", pnlStudent);

        jLabel4.setText("Search:");

        jLabel5.setText("Method:");

        cmbMethod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All" }));

        jLabel6.setText("From (yyyy-MM-dd):");

        jLabel7.setText("To:");

        btnPaymentSearch.setText("Search");
        btnPaymentSearch.addActionListener(this::btnPaymentSearchActionPerformed);

        btnPaymentReset.setText("Reset");
        btnPaymentReset.addActionListener(this::btnPaymentResetActionPerformed);

        tblPayment.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(tblPayment);

        lblPaymentRecords.setText("Records: 0");

        lblPaymentTotal.setText("Total: RM 0.0");

        javax.swing.GroupLayout pnlPaymentLayout = new javax.swing.GroupLayout(pnlPayment);
        pnlPayment.setLayout(pnlPaymentLayout);
        pnlPaymentLayout.setHorizontalGroup(
            pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPaymentLayout.createSequentialGroup()
                .addGap(81, 81, 81)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbMethod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTo, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPaymentReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(80, Short.MAX_VALUE))
            .addComponent(jScrollPane3)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPaymentLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblPaymentRecords)
                .addGap(18, 18, 18)
                .addComponent(lblPaymentTotal)
                .addGap(411, 411, 411))
        );
        pnlPaymentLayout.setVerticalGroup(
            pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPaymentLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(cmbMethod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(txtFrom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(txtTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPaymentSearch)
                    .addComponent(btnPaymentReset))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 538, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPaymentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPaymentRecords)
                    .addComponent(lblPaymentTotal)))
        );

        tabMain.addTab("Payment Records", pnlPayment);

        btnLogout.setText("Logout");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(tabMain))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabMain, javax.swing.GroupLayout.PREFERRED_SIZE, 648, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnLogout)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        logout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void txtStaffSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStaffSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStaffSearchActionPerformed

    private void btnStaffResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffResetActionPerformed
        // TODO add your handling code here:
        txtStaffSearch.setText("");
        cmbStaffRole.setSelectedIndex(0);
        loadStaff();
    }//GEN-LAST:event_btnStaffResetActionPerformed

    private void btnStaffAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffAddActionPerformed
        // TODO add your handling code here:
        addStaff();
    }//GEN-LAST:event_btnStaffAddActionPerformed

    private void btnStudentSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentSearchActionPerformed
        // TODO add your handling code here:
        loadStudents();
    }//GEN-LAST:event_btnStudentSearchActionPerformed

    private void txtStudentSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStudentSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStudentSearchActionPerformed

    private void btnStudentResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentResetActionPerformed
        txtStudentSearch.setText("");
        loadStudents();
    }//GEN-LAST:event_btnStudentResetActionPerformed

    private void btnStaffSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffSearchActionPerformed
        // TODO add your handling code here:
        loadStaff();
    }//GEN-LAST:event_btnStaffSearchActionPerformed

    private void btnStaffUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffUpdateActionPerformed
        // TODO add your handling code here:
        updateStaff();
    }//GEN-LAST:event_btnStaffUpdateActionPerformed

    private void btnStaffDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffDeleteActionPerformed
        // TODO add your handling code here:
        deleteStaff();
    }//GEN-LAST:event_btnStaffDeleteActionPerformed

    private void btnStudentAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentAddActionPerformed
        // TODO add your handling code here:
        addStudent();
    }//GEN-LAST:event_btnStudentAddActionPerformed

    private void btnStudentUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentUpdateActionPerformed
        // TODO add your handling code here:
        updateStudent();
    }//GEN-LAST:event_btnStudentUpdateActionPerformed

    private void btnStudentDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentDeleteActionPerformed
        // TODO add your handling code here:
        deleteStudent();
    }//GEN-LAST:event_btnStudentDeleteActionPerformed

    private void btnPaymentSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentSearchActionPerformed
        // TODO add your handling code here:
        loadPayments();
    }//GEN-LAST:event_btnPaymentSearchActionPerformed

    private void btnPaymentResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentResetActionPerformed
        // TODO add your handling code here:
        txtPaymentSearch.setText("");
        txtFrom.setText("");
        txtTo.setText("");
        cmbMethod.setSelectedIndex(0);
        loadPayments();
    }//GEN-LAST:event_btnPaymentResetActionPerformed

    private void tabMainStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabMainStateChanged
        // TODO add your handling code here:
        reloadCurrentTab();
    }//GEN-LAST:event_tabMainStateChanged

    // Variables declaration - do not modify//GEN-BEGIN:variables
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
    private javax.swing.JComboBox<String> cmbMethod;
    private javax.swing.JComboBox<String> cmbStaffRole;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblPaymentRecords;
    private javax.swing.JLabel lblPaymentTotal;
    private javax.swing.JLabel lblStaffTotal;
    private javax.swing.JLabel lblStudentTotal;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlPayment;
    private javax.swing.JPanel pnlStaff;
    private javax.swing.JPanel pnlStudent;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblPayment;
    private javax.swing.JTable tblStaff;
    private javax.swing.JTable tblStudent;
    private javax.swing.JTextField txtFrom;
    private javax.swing.JTextField txtPaymentSearch;
    private javax.swing.JTextField txtStaffSearch;
    private javax.swing.JTextField txtStudentSearch;
    private javax.swing.JTextField txtTo;
    // End of variables declaration//GEN-END:variables
}