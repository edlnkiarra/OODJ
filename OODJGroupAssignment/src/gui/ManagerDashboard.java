//MAU DI GANTI
package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.*;

public class ManagerDashboard extends JFrame {
    private AdministratorService adminService = new AdministratorService();
    private ReportService reportService = new ReportService();

    // Tab 1
    private DefaultTableModel adminModel;
    private JTable adminTable;
    private JTextField txtAdminSearch = new JTextField(20);

    // Tab 2
    private DefaultTableModel staffModel;
    private JComboBox<String> cbRole = new JComboBox<>(
            new String[]{"All", "Administrator", "Instructor", "Facilities Officer"});
    private JTextField txtStaffName = new JTextField(15);
    private JLabel lblStaffTotal = new JLabel(" ");

    // Tab 3
    private DefaultTableModel revenueModel;
    private JTextField txtRevenueSearch = new JTextField(20);
    private JLabel lblRevenueTotal = new JLabel(" ");

    public ManagerDashboard(Manager manager) {
        setTitle(manager.getMenu());
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Administrators", createAdminPanel());
        tabs.addTab("Staff Report", createStaffPanel());
        tabs.addTab("Revenue Report", createRevenuePanel());

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnLogout);

        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private DefaultTableModel createModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ================= TAB 1: MANAGE ADMINISTRATORS =================
    private JPanel createAdminPanel() {
        adminModel = createModel(new String[]{"ID", "Name", "Email", "Password", "Salary"});
        adminTable = new JTable(adminModel);

        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(txtAdminSearch);
        top.add(btnSearch);
        top.add(btnReset);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JPanel bottom = new JPanel();
        bottom.add(btnAdd);
        bottom.add(btnUpdate);
        bottom.add(btnDelete);

        btnSearch.addActionListener(e -> showAdmins(adminService.search(txtAdminSearch.getText())));
        btnReset.addActionListener(e -> {
            txtAdminSearch.setText("");
            showAdmins(adminService.getAll());
        });
        btnAdd.addActionListener(e -> addAdmin());
        btnUpdate.addActionListener(e -> updateAdmin());
        btnDelete.addActionListener(e -> deleteAdmin());

        showAdmins(adminService.getAll());

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(adminTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void showAdmins(List<Administrator> list) {
        adminModel.setRowCount(0);
        for (Administrator a : list) {
            adminModel.addRow(new Object[]{a.getId(), a.getName(), a.getEmail(), a.getPassword(), a.getSalary()});
        }
    }

    private void addAdmin() {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField password = new JTextField();
        JTextField salary = new JTextField();
        Object[] form = {"Name:", name, "Email:", email, "Password:", password, "Salary:", salary};

        if (JOptionPane.showConfirmDialog(this, form, "Add Administrator",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            adminService.add(name.getText(), email.getText(), password.getText(),
                    Double.parseDouble(salary.getText().trim()));
            showAdmins(adminService.getAll());
        } catch (NumberFormatException ex) {
            showError("Salary must be a number.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void updateAdmin() {
        int row = adminTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a row first.");
            return;
        }
        String id = adminModel.getValueAt(row, 0).toString();
        JTextField name = new JTextField(adminModel.getValueAt(row, 1).toString());
        JTextField email = new JTextField(adminModel.getValueAt(row, 2).toString());
        JTextField password = new JTextField(adminModel.getValueAt(row, 3).toString());
        JTextField salary = new JTextField(adminModel.getValueAt(row, 4).toString());
        Object[] form = {"Name:", name, "Email:", email, "Password:", password, "Salary:", salary};

        if (JOptionPane.showConfirmDialog(this, form, "Update " + id,
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            adminService.update(id, name.getText(), email.getText(), password.getText(),
                    Double.parseDouble(salary.getText().trim()));
            showAdmins(adminService.getAll());
        } catch (NumberFormatException ex) {
            showError("Salary must be a number.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteAdmin() {
        int row = adminTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a row first.");
            return;
        }
        String id = adminModel.getValueAt(row, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Delete " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                adminService.delete(id);
                showAdmins(adminService.getAll());
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        }
    }

    // ================= TAB 2: STAFF REPORT =================
    private JPanel createStaffPanel() {
        staffModel = createModel(new String[]{"ID", "Name", "Email", "Role", "Salary"});

        JButton btnFilter = new JButton("Filter");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Role:"));
        top.add(cbRole);
        top.add(new JLabel("Name:"));
        top.add(txtStaffName);
        top.add(btnFilter);

        btnFilter.addActionListener(e -> showStaff());
        showStaff();

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(staffModel)), BorderLayout.CENTER);
        panel.add(lblStaffTotal, BorderLayout.SOUTH);
        return panel;
    }

    private void showStaff() {
        Role role = null;
        if (!cbRole.getSelectedItem().equals("All")) {
            role = Role.fromString(cbRole.getSelectedItem().toString());
        }
        List<Staff> list = reportService.getStaffReport(role, txtStaffName.getText());

        staffModel.setRowCount(0);
        for (Staff s : list) {
            staffModel.addRow(new Object[]{s.getId(), s.getName(), s.getEmail(), s.getRole(), s.getSalary()});
        }
        lblStaffTotal.setText(" Total: " + list.size()
                + "   |   Administrator: " + reportService.countRole(list, Role.ADMINISTRATOR)
                + "   |   Instructor: " + reportService.countRole(list, Role.INSTRUCTOR)
                + "   |   Facilities Officer: " + reportService.countRole(list, Role.FACILITIES_OFFICER));
    }

    // ================= TAB 3: REVENUE REPORT =================
    private JPanel createRevenuePanel() {
        revenueModel = createModel(
                new String[]{"Payment ID", "Booking ID", "Student ID", "Amount (RM)", "Date", "Method"});

        JButton btnSearch = new JButton("Search");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(txtRevenueSearch);
        top.add(btnSearch);

        btnSearch.addActionListener(e -> showRevenue());
        showRevenue();

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(revenueModel)), BorderLayout.CENTER);
        panel.add(lblRevenueTotal, BorderLayout.SOUTH);
        return panel;
    }

    private void showRevenue() {
        List<Payment> list = reportService.getRevenueReport(txtRevenueSearch.getText());

        revenueModel.setRowCount(0);
        for (Payment p : list) {
            revenueModel.addRow(new Object[]{p.getPaymentId(), p.getBookingId(), p.getId(),
                String.format("%.2f", p.getAmount()), p.getPaymentDate(), p.getMethod()});
        }
        lblRevenueTotal.setText(String.format(" Total Revenue: RM %.2f", reportService.getTotalRevenue(list)));
    }
}
