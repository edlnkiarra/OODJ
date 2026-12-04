package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.AdministratorService;

public class AdministratorDashboard extends JFrame {

    private AdministratorService service = new AdministratorService();
    private Administrator admin;

    // staff tab
    private JTextField txtStaffSearch;
    private JComboBox<Object> cmbStaffRole;
    private JTable tblStaff;
    private DefaultTableModel staffModel;
    private JLabel lblStaffTotal;

    // student tab
    private JTextField txtStudentSearch;
    private JTable tblStudent;
    private DefaultTableModel studentModel;
    private JLabel lblStudentTotal;

    // payment tab
    private JTextField txtPaymentSearch;
    private JComboBox<String> cmbMethod;
    private JTextField txtFrom;
    private JTextField txtTo;
    private JTable tblPayment;
    private DefaultTableModel paymentModel;
    private JLabel lblPaymentTotal;

    private JTabbedPane tabMain;

    public AdministratorDashboard(Administrator admin) {
        this.admin = admin;
        setTitle("Administrator Dashboard - " + admin.getName());
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createDashboard();
        loadStaff();
        loadStudents();
        loadPayments();
    }

    // ================= layout =================

    private void createDashboard() {
        setLayout(new BorderLayout(10, 10));

        // HEADER
        JLabel title = new JLabel("ADMINISTRATOR DASHBOARD - " + admin.getName(), SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(title, BorderLayout.NORTH);

        // TABS (each tab is one thing the administrator can do)
        tabMain = new JTabbedPane();
        tabMain.addTab("Manage Staff", createStaffTab());
        tabMain.addTab("Manage Students", createStudentTab());
        tabMain.addTab("Payment Records", createPaymentTab());
        // reload the table when the tab is opened, so changes from other roles are shown
        tabMain.addChangeListener(e -> reloadCurrentTab());
        add(tabMain, BorderLayout.CENTER);

        // LOGOUT
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnLogout);
        add(bottom, BorderLayout.SOUTH);
    }

    // a table that cannot be edited by typing in the cells
    private DefaultTableModel createModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    private JPanel createStaffTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // search row
        txtStaffSearch = new JTextField(18);
        cmbStaffRole = new JComboBox<>(new Object[]{"All", Role.INSTRUCTOR, Role.FACILITIES_OFFICER, Role.ATTENDANCE_OFFICER});
        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(txtStaffSearch);
        top.add(new JLabel("Role:"));
        top.add(cmbStaffRole);
        top.add(btnSearch);
        top.add(btnReset);
        panel.add(top, BorderLayout.NORTH);

        // table
        staffModel = createModel(new String[]{"ID", "Name", "Email", "Role", "Salary", "Specialization", "Rating"});
        tblStaff = createTable(staffModel);
        panel.add(new JScrollPane(tblStaff), BorderLayout.CENTER);

        // button row
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        lblStaffTotal = new JLabel(" ");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnAdd);
        bottom.add(btnUpdate);
        bottom.add(btnDelete);
        bottom.add(Box.createHorizontalStrut(30));
        bottom.add(lblStaffTotal);
        panel.add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> loadStaff());
        txtStaffSearch.addActionListener(e -> loadStaff());
        btnReset.addActionListener(e -> {
            txtStaffSearch.setText("");
            cmbStaffRole.setSelectedIndex(0);
            loadStaff();
        });
        btnAdd.addActionListener(e -> addStaff());
        btnUpdate.addActionListener(e -> updateStaff());
        btnDelete.addActionListener(e -> deleteStaff());
        return panel;
    }

    private JPanel createStudentTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        txtStudentSearch = new JTextField(18);
        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(txtStudentSearch);
        top.add(btnSearch);
        top.add(btnReset);
        panel.add(top, BorderLayout.NORTH);

        studentModel = createModel(new String[]{"ID", "Name", "Email", "Martial Art"});
        tblStudent = createTable(studentModel);
        panel.add(new JScrollPane(tblStudent), BorderLayout.CENTER);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        lblStudentTotal = new JLabel(" ");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnAdd);
        bottom.add(btnUpdate);
        bottom.add(btnDelete);
        bottom.add(Box.createHorizontalStrut(30));
        bottom.add(lblStudentTotal);
        panel.add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> loadStudents());
        txtStudentSearch.addActionListener(e -> loadStudents());
        btnReset.addActionListener(e -> {
            txtStudentSearch.setText("");
            loadStudents();
        });
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        return panel;
    }

    private JPanel createPaymentTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        txtPaymentSearch = new JTextField(14);
        cmbMethod = new JComboBox<>();
        txtFrom = new JTextField(8);
        txtTo = new JTextField(8);
        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(txtPaymentSearch);
        top.add(new JLabel("Method:"));
        top.add(cmbMethod);
        top.add(new JLabel("From (yyyy-MM-dd):"));
        top.add(txtFrom);
        top.add(new JLabel("To:"));
        top.add(txtTo);
        top.add(btnSearch);
        top.add(btnReset);
        panel.add(top, BorderLayout.NORTH);

        paymentModel = createModel(new String[]{"Payment ID", "Booking ID", "Student ID", "Student Name", "Class", "Amount", "Date", "Method"});
        tblPayment = createTable(paymentModel);
        panel.add(new JScrollPane(tblPayment), BorderLayout.CENTER);

        lblPaymentTotal = new JLabel("Total: RM 0.0");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(lblPaymentTotal);
        panel.add(bottom, BorderLayout.SOUTH);

        loadMethodList();
        btnSearch.addActionListener(e -> loadPayments());
        txtPaymentSearch.addActionListener(e -> loadPayments());
        btnReset.addActionListener(e -> {
            txtPaymentSearch.setText("");
            txtFrom.setText("");
            txtTo.setText("");
            loadMethodList();
            loadPayments();
        });
        return panel;
    }

    // ================= load tables =================

    private void reloadCurrentTab() {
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

    private Role getSelectedStaffRole() {
        Object selected = cmbStaffRole.getSelectedItem();
        if (selected instanceof Role) {
            return (Role) selected;
        }
        return null;     // "All"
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

    // fill the method list with the methods that exist in payments.txt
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
            for (Payment p : list) {
                paymentModel.addRow(new Object[]{p.getPaymentId(), p.getBookingId(), p.getId(),
                    service.getStudentName(p.getId()), service.getClassName(p.getBookingId()),
                    p.getAmount(), p.getPaymentDate(), p.getMethod()});
            }
            lblPaymentTotal.setText("Records: " + list.size() + "      Total: RM " + service.getTotalAmount(list));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // ================= staff buttons =================

    // ask one question, return null when the user presses Cancel
    private String ask(String label, String oldValue) {
        return JOptionPane.showInputDialog(this, label, oldValue);
    }

    private void addStaff() {
        Object[] roles = {Role.INSTRUCTOR, Role.FACILITIES_OFFICER, Role.ATTENDANCE_OFFICER};
        Object role = JOptionPane.showInputDialog(this, "Role:", "Add Staff",
                JOptionPane.QUESTION_MESSAGE, null, roles, roles[0]);
        if (role == null) return;
        saveStaff(null, (Role) role, new String[]{"", "", "", "", ""});
    }

    private void updateStaff() {
        int row = tblStaff.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        String id = tblStaff.getValueAt(row, 0).toString();
        Role role = (Role) tblStaff.getValueAt(row, 3);
        // the password is not shown in the table, so read it from the file
        String password = "";
        for (Staff s : service.getAllStaff()) {
            if (s.getId().equals(id)) {
                password = s.getPassword();
            }
        }
        String special = tblStaff.getValueAt(row, 5).toString();
        saveStaff(id, role, new String[]{
            tblStaff.getValueAt(row, 1).toString(),   // name
            tblStaff.getValueAt(row, 2).toString(),   // email
            password,
            tblStaff.getValueAt(row, 4).toString(),   // salary
            special.equals("-") ? "" : special        // specialization
        });
    }

    // id == null means Add, otherwise Update. old = first values of the input boxes
    private void saveStaff(String id, Role role, String[] old) {
        String name = ask("Name:", old[0]);
        if (name == null) return;
        String email = ask("Email:", old[1]);
        if (email == null) return;
        String password = ask("Password:", old[2]);
        if (password == null) return;
        String salary = ask("Salary:", old[3]);
        if (salary == null) return;
        String special = "";
        if (role == Role.INSTRUCTOR) {
            special = ask("Specialization (Karate, Judo, ...):", old[4]);
            if (special == null) return;
        }
        try {
            double sal = Double.parseDouble(salary.trim());
            if (id == null) {
                service.addStaff(role, name, email, password, sal, special);
            } else {
                service.updateStaff(id, name, email, password, sal, special);
            }
            loadStaff();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Salary must be a number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteStaff() {
        int row = tblStaff.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        String id = tblStaff.getValueAt(row, 0).toString();
        String message = "Delete " + id + "?";
        if (tblStaff.getValueAt(row, 3) == Role.INSTRUCTOR) {
            int classes = service.countClasses(id);
            if (classes > 0) {
                message += "\nWarning: this instructor teaches " + classes + " class(es).";
            }
        }
        int answer = JOptionPane.showConfirmDialog(this, message);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                service.deleteStaff(id);
                loadStaff();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    // ================= student buttons =================

    private void addStudent() {
        saveStudent(null, new String[]{"", "", "", ""});
    }

    private void updateStudent() {
        int row = tblStudent.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        String id = tblStudent.getValueAt(row, 0).toString();
        String password = "";
        for (Student s : service.getAllStudents()) {
            if (s.getId().equals(id)) {
                password = s.getPassword();
            }
        }
        saveStudent(id, new String[]{
            tblStudent.getValueAt(row, 1).toString(),   // name
            tblStudent.getValueAt(row, 2).toString(),   // email
            password,
            tblStudent.getValueAt(row, 3).toString()    // martial art
        });
    }

    // id == null means Add, otherwise Update
    private void saveStudent(String id, String[] old) {
        String name = ask("Name:", old[0]);
        if (name == null) return;
        String email = ask("Email:", old[1]);
        if (email == null) return;
        String password = ask("Password:", old[2]);
        if (password == null) return;
        String art = ask("Martial art (Karate, Judo, ...):", old[3]);
        if (art == null) return;
        try {
            if (id == null) {
                service.addStudent(name, email, password, art);
            } else {
                service.updateStudent(id, name, email, password, art);
            }
            loadStudents();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteStudent() {
        int row = tblStudent.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        String id = tblStudent.getValueAt(row, 0).toString();
        String message = "Delete " + id + "?";
        int bookings = service.countBookings(id);
        int payments = service.countPayments(id);
        if (bookings + payments > 0) {
            message += "\nThis student has " + bookings + " booking(s) and " + payments
                    + " payment(s). The payment records are kept.";
        }
        int answer = JOptionPane.showConfirmDialog(this, message);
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
        new gui.LoginFrame().setVisible(true);
        this.dispose();
    }
}