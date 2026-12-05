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
    
    // *****
    public ManagerDashboard(Manager manager) {
        initComponents();
        setTitle("SDAMS - Manager Dashboard ("+manager.getEmail()+")");
        lblWelcome.setText("Welcome, "+ manager.getName()+ " | Role: Manager");
        
        loadAdmins(managerService.getAll());
        loadStaffReport();
        loadFilteredRevenue();
    }
    
    private void logout() {
    new gui.LoginFrame().setVisible(true);
    this.dispose();
    }
    
    //***
    private void loadAdmins(List <Administrator> list){
        DefaultTableModel model = (DefaultTableModel) tblAdmin.getModel();
        model.setRowCount(0);             // emptying the table
        for (Administrator a : list) {
            model.addRow(new Object[]{a.getId(), a.getName(), a.getEmail(), a.getPassword(), a.getSalary()});
        }
    }
    
    // ** id == null berarti Add, selain itu Update. old = isi awal kotak input
    private void saveAdmin(String id, String[] old) {
        String name = JOptionPane.showInputDialog(this, "Name:", old[0]);
        if (name == null) return;                 // null = user menekan Cancel
        String email = JOptionPane.showInputDialog(this, "Email:", old[1]);
        if (email == null) return;
        String password = JOptionPane.showInputDialog(this, "Password:", old[2]);
        if (password == null) return;
        String salary = JOptionPane.showInputDialog(this, "Salary:", old[3]);
        if (salary == null) return;

        try {
            double sal = Double.parseDouble(salary.trim());
            if (id == null) {
                managerService.add(name, email, password, sal);
            } else {
                managerService.update(id, name, email, password, sal);
            }
            loadAdmins(managerService.getAll());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Salary must be a number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    
    // **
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
    // **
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

    //****
    private void loadFilteredRevenue() {
    try {
        String keyword = txtRevenueSearch.getText().trim();
        String year = cbRevYear.getSelectedItem().toString();
        String month = cbRevMonth.getSelectedItem().toString();
        String method = cbRevMethod.getSelectedItem().toString();

        DefaultTableModel model = (DefaultTableModel) tblRevenue.getModel();
        model.setRowCount(0);

        List<Payment> filtered = new java.util.ArrayList<>();
        for (Payment p : managerService.getRevenueReport(keyword)) {
            String date = p.getPaymentDate(); // contoh: 2026-11-01

            boolean okYear = year.equals("All") || date.startsWith(year);
            boolean okMonth = month.equals("All") || date.contains("-" + month + "-");
            boolean okMethod = method.equals("All") || p.getMethod().equalsIgnoreCase(method);

            if (okYear && okMonth && okMethod) {
                filtered.add(p);
                model.addRow(new Object[]{
                    p.getPaymentId(),
                    p.getBookingId(),
                    p.getId(),
                    String.format("%.2f", p.getAmount()),
                    p.getPaymentDate(),
                    p.getMethod()
                });
            }
        }

        double total = managerService.getTotalRevenue(filtered);
        lblRevenueTotal.setText(String.format(
            "Total Registrations: %d   |   Total Revenue: RM %.2f",
            filtered.size(), total
        ));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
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
        txtRevenueSearch = new javax.swing.JTextField();
        btnRevenueSearch = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblRevenue = new javax.swing.JTable();
        lblRevenueTotal = new javax.swing.JLabel();
        btnRevenueReset = new javax.swing.JButton();
        cbRevYear = new javax.swing.JComboBox<>();
        cbRevMonth = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cbRevMethod = new javax.swing.JComboBox<>();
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
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 841, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblStaffTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 684, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(30, Short.MAX_VALUE))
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

        jLabel5.setText("Search:");

        txtRevenueSearch.addActionListener(this::txtRevenueSearchActionPerformed);

        btnRevenueSearch.setText("Search");
        btnRevenueSearch.addActionListener(this::btnRevenueSearchActionPerformed);

        tblRevenue.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Payment ID", "Booking ID", "Student ID", "Amount (RM)", "Date", "Method"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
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

        jLabel8.setText("Method:");

        cbRevMethod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Cash", "Card", "Transfer" }));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRevenueTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 552, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel3Layout.createSequentialGroup()
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtRevenueSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(30, 30, 30)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(cbRevYear, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(cbRevMonth, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jLabel8)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(cbRevMethod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 818, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(63, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnRevenueSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRevenueReset, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(80, 80, 80))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtRevenueSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbRevYear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbRevMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8)
                    .addComponent(cbRevMethod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRevenueSearch))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addComponent(btnRevenueReset)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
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
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    // ****
    private void btnAdminDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminDeleteActionPerformed
        int row = tblAdmin.getSelectedRow();
        if (row<0){
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        String id = tblAdmin.getValueAt(row, 0).toString();   // kolom 0 = ID
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + id + "?");
        if (answer == JOptionPane.YES_OPTION) {
            try {
                managerService.delete(id);
                loadAdmins(managerService.getAll());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnAdminDeleteActionPerformed

    private void txtRevenueSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRevenueSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRevenueSearchActionPerformed

    private void btnAdminSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminSearchActionPerformed
        loadAdmins(managerService.search(txtAdminSearch.getText()));
    }//GEN-LAST:event_btnAdminSearchActionPerformed

    private void btnAdminResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminResetActionPerformed
        txtAdminSearch.setText("");
        loadAdmins(managerService.getAll());
    }//GEN-LAST:event_btnAdminResetActionPerformed

    // **
    private void btnAdminAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminAddActionPerformed
        saveAdmin(null, new String[]{"","","",""});
    }//GEN-LAST:event_btnAdminAddActionPerformed

    //**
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
        txtRevenueSearch.setText("");
        cbRevYear.setSelectedIndex(0);
        cbRevMonth.setSelectedIndex(0);
        cbRevMethod.setSelectedIndex(0);
        loadFilteredRevenue();
    }//GEN-LAST:event_btnRevenueResetActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdminAdd;
    private javax.swing.JButton btnAdminDelete;
    private javax.swing.JButton btnAdminReset;
    private javax.swing.JButton btnAdminSearch;
    private javax.swing.JButton btnAdminUpdate;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRevenueReset;
    private javax.swing.JButton btnRevenueSearch;
    private javax.swing.JButton btnStaffFilter;
    private javax.swing.JButton btnStaffReset;
    private javax.swing.JComboBox<String> cbRevMethod;
    private javax.swing.JComboBox<String> cbRevMonth;
    private javax.swing.JComboBox<String> cbRevYear;
    private javax.swing.JComboBox<String> cbStaffRole;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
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
    private javax.swing.JTextField txtRevenueSearch;
    private javax.swing.JTextField txtStaffName;
    // End of variables declaration//GEN-END:variables
}
