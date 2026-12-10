/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package gui;

import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.*;

/**
 *
 * @author edeli
 */
public class ManagerDashboard extends javax.swing.JFrame {
    private ManagerService managerService = new ManagerService();;
    
    // set up the dashboard and load initial data for all tabs
    public ManagerDashboard(Manager manager) {
        initComponents();
        setTitle("SDAMS - Manager Dashboard ("+manager.getEmail()+")");
        lblWelcome.setText("Welcome, "+ manager.getName());
        
        loadAdmins(managerService.getAll());
        loadStaffReport();
        loadFilteredRevenue();
    }
    
    // return to login screen and close this window
    private void logout() {
    int answer = JOptionPane.showConfirmDialog( this,"Are you sure you want to logout?","Confirm Logout",JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            new gui.LoginFrame().setVisible(true);
            this.dispose();
        }
    }
    
    // fill the admin table with the given list
    private void loadAdmins(List <Administrator> list){
        DefaultTableModel model = (DefaultTableModel) tblAdmin.getModel();
        model.setRowCount(0); // clear old rows first
        for (Administrator a : list) {
            model.addRow(new Object[]{a.getId(), a.getName(), a.getEmail(), a.getPassword(), a.getSalary()});
        }
    }
    
    // show a dialog too add new admin (when id is null)
    // or update an existing one
    private void saveAdmin(String id, String[] old) {
        javax.swing.JTextField name = new javax.swing.JTextField(old[0]);
        javax.swing.JTextField email = new javax.swing.JTextField(old[1]);
        javax.swing.JTextField password = new javax.swing.JTextField(old[2]);
        javax.swing.JTextField salary = new javax.swing.JTextField(old[3]);

        Object[] form = {"Name:", name, "Email:", email, "Password:", password, "Salary:", salary};

        String title = (id == null) ? "Add Administrator" : "Update Administrator (" + id + ")";
        int answer = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double sal = Double.parseDouble(salary.getText().trim());
            if (id == null) {
                managerService.add(name.getText(), email.getText(), password.getText(), sal);
            } else {
                managerService.update(id, name.getText(), email.getText(), password.getText(), sal);
            }
            loadAdmins(managerService.getAll());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Salary must be a number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    
    // convert the selected role dropdown text into a role enum (or null for "All")
    private Role getSelectedStaffRole() {
    String selected = (String) cbStaffRole.getSelectedItem();
    if (selected == null || selected.equalsIgnoreCase("All")) {
        return null;
    }
    if (selected.equalsIgnoreCase("Administrator")) {
        return Role.ADMINISTRATOR;
    }
    if (selected.equalsIgnoreCase("Instructor")) {
        return Role.INSTRUCTOR;
    }
    if (selected.equalsIgnoreCase("Facilities Officer")) {
        return Role.FACILITIES_OFFICER;
    }
    if (selected.equalsIgnoreCase("Manager")) {
        return Role.MANAGER;
    }
    if (selected.equalsIgnoreCase("Attendance Officer")) {
        return Role.ATTENDANCE_OFFICER;
    }
    return null;
}
    // load filtered staff rows and update the role count 
    private void loadStaffReport() {
        try {
            Role role = getSelectedStaffRole();
            String name = txtStaffName.getText();
            List<Staff> list = managerService.getStaffReport(role, name);

            DefaultTableModel model = (DefaultTableModel) tblStaff.getModel();
            model.setRowCount(0);
            for (Staff s : list) {
                model.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getEmail(),
                    s.getRole(),
                    s.getSalary()
                });
            }

            lblStaffTotal.setText("Total Staff: " + list.size());
            // count each staff role for the summary label
            int mgr = managerService.countRole(list, Role.MANAGER);
            int adm = managerService.countRole(list, Role.ADMINISTRATOR);
            int ins = managerService.countRole(list, Role.INSTRUCTOR);
            int fac = managerService.countRole(list, Role.FACILITIES_OFFICER);
            int att = managerService.countRole(list, Role.ATTENDANCE_OFFICER);

            lblStaffTotal.setText(String.format(
                "Total: %d  (Manager: %d, Admin: %d, Instructor: %d, Facilities: %d, Attendance: %d)",
                list.size(), mgr, adm, ins, fac, att
            ));
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // summary stats for the current shown revenue table 
    private int totalCount;
    private double totalRevenue;
    private String bestPeriod;
    private double bestRevenue;

    // build the revenue table  by year and month/year view
    private void loadFilteredRevenue() {
        try {
            String year = cbRevYear.getSelectedItem().toString();
            String month = cbRevMonth.getSelectedItem().toString();
            boolean monthly = cbRevView.getSelectedItem().toString().equals("Monthly");

            DefaultTableModel model = (DefaultTableModel) tblRevenue.getModel();
            model.setRowCount(0);
            totalCount = 0;
            totalRevenue = 0;
            bestPeriod = "-";
            bestRevenue = 0;

            List<Payment> list = managerService.getRevenueReport("");
            String[] years = {"2025", "2026"};

            for (String y : years) {
                if (!year.equals("All") && !year.equals(y)) {
                    continue;
                }
                if (monthly) {
                    for (int m = 1; m <= 12; m++) {
                        String mm = String.format("%02d", m);
                        if (!month.equals("All") && !month.equals(mm)) {
                            continue;
                        }
                        addPeriodRow(model, list, y + "-" + mm);
                    }
                } else {
                    addPeriodRow(model, list, y);
                }
            }

            double avg = totalCount == 0 ? 0 : totalRevenue / totalCount;
            lblRevenueTotal.setText(String.format(
                "Registrations: %d   |   Revenue: RM %.2f   |   Avg: RM %.2f   |   Best: %s",
                totalCount, totalRevenue, avg, bestPeriod));

            if (totalCount == 0) {
                JOptionPane.showMessageDialog(this, "No revenue found for this filter.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // add one period row if there are payments matching that date prefix 
    private void addPeriodRow(DefaultTableModel model, List<Payment> list, String period) {
        int count = 0;
        double revenue = 0;
        for (Payment p : list) {
            if (p.getPaymentDate().startsWith(period)) {
                count++;
                revenue += p.getAmount();
            }
        }
        if (count > 0) {
            model.addRow(new Object[]{period, count, String.format("%.2f", revenue)});
            totalCount += count;
            totalRevenue += revenue;
            // track the period with the highest revenue
            if (revenue > bestRevenue) {
                bestRevenue = revenue;
                bestPeriod = period;
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        tabMain = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtAdminSearch = new javax.swing.JTextField();
        btnAdminSearch = new javax.swing.JButton();
        btnAdminReset = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAdmin = new javax.swing.JTable();
        btnAdminAdd = new javax.swing.JButton();
        btnAdminUpdate = new javax.swing.JButton();
        btnAdminDelete = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        cbStaffRole = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtStaffName = new javax.swing.JTextField();
        btnStaffFilter = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblStaff = new javax.swing.JTable();
        lblStaffTotal = new javax.swing.JLabel();
        btnStaffReset = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        btnRevenueSearch = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblRevenue = new javax.swing.JTable();
        lblRevenueTotal = new javax.swing.JLabel();
        btnRevenueReset = new javax.swing.JButton();
        cbRevYear = new javax.swing.JComboBox<>();
        cbRevMonth = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        cbRevView = new javax.swing.JComboBox<>();
        btnRevenueExport = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        lblWelcome = new javax.swing.JLabel();

        jLabel2.setText("jLabel2");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Search:");

        btnAdminSearch.setText("Search");
        btnAdminSearch.addActionListener(this::btnAdminSearchActionPerformed);

        btnAdminReset.setText("Reset");
        btnAdminReset.addActionListener(this::btnAdminResetActionPerformed);

        tblAdmin.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Email", "Password", "Salary"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblAdmin);

        btnAdminAdd.setText("Add");
        btnAdminAdd.addActionListener(this::btnAdminAddActionPerformed);

        btnAdminUpdate.setText("Update");
        btnAdminUpdate.addActionListener(this::btnAdminUpdateActionPerformed);

        btnAdminDelete.setText("Delete");
        btnAdminDelete.addActionListener(this::btnAdminDeleteActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 848, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtAdminSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnAdminSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnAdminReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(28, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnAdminAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnAdminUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnAdminDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtAdminSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAdminSearch)
                    .addComponent(btnAdminReset))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdminAdd)
                    .addComponent(btnAdminUpdate)
                    .addComponent(btnAdminDelete))
                .addContainerGap(42, Short.MAX_VALUE))
        );

        tabMain.addTab("Manage Administrator", jPanel1);

        jLabel3.setText("Role:");

        cbStaffRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Manager", "Administrator", "Instructor", "Facilities Officer", "Attendance Officer" }));

        jLabel4.setText("Name:");

        btnStaffFilter.setText("Filter");
        btnStaffFilter.addActionListener(this::btnStaffFilterActionPerformed);

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Email", "Role", "Salary"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblStaff);

        lblStaffTotal.setText(" ");

        btnStaffReset.setText("Reset");
        btnStaffReset.addActionListener(this::btnStaffResetActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtStaffName))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cbStaffRole, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(28, 28, 28)
                        .addComponent(btnStaffFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnStaffReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblStaffTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 684, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 840, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(31, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cbStaffRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtStaffName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStaffFilter)
                    .addComponent(btnStaffReset))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStaffTotal)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        tabMain.addTab("Staff Report", jPanel2);

        jLabel5.setText("View:");

        btnRevenueSearch.setText("Generate");
        btnRevenueSearch.addActionListener(this::btnRevenueSearchActionPerformed);

        tblRevenue.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Period", "Total Registration", "Revenue (RM)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblRevenue);

        lblRevenueTotal.setText("Total Revenue: RM 0.0");

        btnRevenueReset.setText("Reset");
        btnRevenueReset.addActionListener(this::btnRevenueResetActionPerformed);

        cbRevYear.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "2025", "2026" }));

        cbRevMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12" }));

        jLabel6.setText("Year:");

        jLabel7.setText("Month:");

        cbRevView.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Monthly", "Yearly" }));

        btnRevenueExport.setText("Export PDF");
        btnRevenueExport.addActionListener(this::btnRevenueExportActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRevenueTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 552, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbRevView, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(cbRevYear, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbRevMonth, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(64, 64, 64)
                                .addComponent(btnRevenueSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnRevenueReset, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(124, 124, 124)
                                .addComponent(btnRevenueExport, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(85, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 839, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cbRevYear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(cbRevView, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(cbRevMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRevenueSearch)
                    .addComponent(btnRevenueReset))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addComponent(btnRevenueExport)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRevenueTotal)
                .addGap(40, 40, 40))
        );

        tabMain.addTab("Revenue Report", jPanel3);

        btnLogout.setText("Logout");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblWelcome.setText("Manager Dashboard");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabMain)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(64, 64, 64))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabMain, javax.swing.GroupLayout.PREFERRED_SIZE, 443, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogout)
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // delete the selected admin after asking confirmation
    private void btnAdminDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminDeleteActionPerformed
        int row = tblAdmin.getSelectedRow();
        if (row<0){
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        String id = tblAdmin.getValueAt(row, 0).toString();   // column 0 = ID
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + id + "?",
        "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                managerService.delete(id);
                loadAdmins(managerService.getAll());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnAdminDeleteActionPerformed

    // filter the admin table by search text 
    private void btnAdminSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminSearchActionPerformed
        loadAdmins(managerService.search(txtAdminSearch.getText()));
    }//GEN-LAST:event_btnAdminSearchActionPerformed

    // clear the admin search box and show all admins 
    private void btnAdminResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminResetActionPerformed
        txtAdminSearch.setText("");
        loadAdmins(managerService.getAll());
    }//GEN-LAST:event_btnAdminResetActionPerformed

    // open the form to add a new admin
    private void btnAdminAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminAddActionPerformed
        saveAdmin(null, new String[]{"","","",""});
    }//GEN-LAST:event_btnAdminAddActionPerformed

    // open the form pre-filled with the selected admin's details
    private void btnAdminUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminUpdateActionPerformed
        int row = tblAdmin.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        String id = tblAdmin.getValueAt(row, 0).toString();
        String[] old = {
            tblAdmin.getValueAt(row, 1).toString(),   // name
            tblAdmin.getValueAt(row, 2).toString(),   // email
            tblAdmin.getValueAt(row, 3).toString(),   // password
            tblAdmin.getValueAt(row, 4).toString()    // salary
        };
        saveAdmin(id, old);
    }//GEN-LAST:event_btnAdminUpdateActionPerformed

    private void btnStaffFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffFilterActionPerformed
        // TODO add your handling code here:
        loadStaffReport();
    }//GEN-LAST:event_btnStaffFilterActionPerformed

    private void btnRevenueSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRevenueSearchActionPerformed
        // TODO add your handling code here:
        loadFilteredRevenue();
    }//GEN-LAST:event_btnRevenueSearchActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        logout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnStaffResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffResetActionPerformed
        // TODO add your handling code here:
        cbStaffRole.setSelectedIndex(0);
        txtStaffName.setText("");
        loadStaffReport();
    }//GEN-LAST:event_btnStaffResetActionPerformed

    private void btnRevenueResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRevenueResetActionPerformed
        // TODO add your handling code here:
        cbRevView.setSelectedIndex(0);
        cbRevYear.setSelectedIndex(0);
        cbRevMonth.setSelectedIndex(0);
        loadFilteredRevenue();
    }//GEN-LAST:event_btnRevenueResetActionPerformed

    // format the revenue table as plain text and open the print/PDF dialog
    private void btnRevenueExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRevenueExportActionPerformed
        // TODO add your handling code here:
        if (tblRevenue.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No revenue data to export.",
                    "Export PDF", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String view = cbRevView.getSelectedItem().toString();
            String year = cbRevYear.getSelectedItem().toString();
            String month = cbRevMonth.getSelectedItem().toString();
            String dateNow = java.time.LocalDate.now().toString();
            double avg = totalCount == 0 ? 0 : totalRevenue / totalCount;

            // build report text
            StringBuilder sb = new StringBuilder();
            sb.append("SDAMS - REVENUE REPORT\n");
            sb.append("============================================================\n");
            sb.append("View      : ").append(view).append("\n");
            sb.append("Year      : ").append(year).append("\n");
            sb.append("Month     : ").append(month).append("\n");
            sb.append("Date      : ").append(dateNow).append("\n");
            sb.append("------------------------------------------------------------\n");
            sb.append(String.format("%-15s %-22s %s%n", "Period", "Total Registration", "Revenue (RM)"));
            sb.append("------------------------------------------------------------\n");

            for (int i = 0; i < tblRevenue.getRowCount(); i++) {
                String period = String.valueOf(tblRevenue.getValueAt(i, 0));
                String reg = String.valueOf(tblRevenue.getValueAt(i, 1));
                String rev = String.valueOf(tblRevenue.getValueAt(i, 2));
                sb.append(String.format("%-15s %-22s RM %s%n", period, reg, rev));
            }

            sb.append("------------------------------------------------------------\n");
            sb.append("Total Registrations : ").append(totalCount).append("\n");
            sb.append("Total Revenue       : RM ").append(String.format("%.2f", totalRevenue)).append("\n");
            sb.append("Average Revenue     : RM ").append(String.format("%.2f", avg)).append("\n");
            sb.append("Best Period         : ").append(bestPeriod).append("\n");
            sb.append("============================================================\n");

            javax.swing.JEditorPane pane = new javax.swing.JEditorPane("text/plain", sb.toString());
            pane.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 10));
            pane.setEditable(false);

            boolean done = pane.print(
                null,
                new java.text.MessageFormat("Page {0}"),
                true,
                null,
                null,
                true
            );

            if (done) {
                JOptionPane.showMessageDialog(this, "Revenue report exported successfully!",
                        "Export PDF", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to export: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRevenueExportActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdminAdd;
    private javax.swing.JButton btnAdminDelete;
    private javax.swing.JButton btnAdminReset;
    private javax.swing.JButton btnAdminSearch;
    private javax.swing.JButton btnAdminUpdate;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRevenueExport;
    private javax.swing.JButton btnRevenueReset;
    private javax.swing.JButton btnRevenueSearch;
    private javax.swing.JButton btnStaffFilter;
    private javax.swing.JButton btnStaffReset;
    private javax.swing.JComboBox<String> cbRevMonth;
    private javax.swing.JComboBox<String> cbRevView;
    private javax.swing.JComboBox<String> cbRevYear;
    private javax.swing.JComboBox<String> cbStaffRole;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblRevenueTotal;
    private javax.swing.JLabel lblStaffTotal;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblAdmin;
    private javax.swing.JTable tblRevenue;
    private javax.swing.JTable tblStaff;
    private javax.swing.JTextField txtAdminSearch;
    private javax.swing.JTextField txtStaffName;
    // End of variables declaration//GEN-END:variables
}
