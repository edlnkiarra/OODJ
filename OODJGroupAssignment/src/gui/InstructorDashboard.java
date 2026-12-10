package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.InstructorService;

/** Instructor workspace. Data access is delegated to InstructorService and persisted in text files. */
public class InstructorDashboard extends javax.swing.JFrame {
    private final Instructor instructor;
    private final InstructorService service = new InstructorService();
    // Component names intentionally match InstructorDashboard.form for NetBeans GUI Builder.
    private DefaultTableModel classModel, issueModel, ratingModel;

    public InstructorDashboard(Instructor instructor) {
        if (instructor == null) throw new IllegalArgumentException("Instructor is required");
        this.instructor = instructor;
        initComponents();
        btnLogout.addActionListener(e -> logout());
        setTitle("Self Defence Academy - Instructor Dashboard");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        refreshAll();
    }
    
    private void logout() {
        int answer = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        if (answer == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        tabs = new javax.swing.JTabbedPane();
        classPanel = new javax.swing.JPanel();
        issuePanel = new javax.swing.JPanel();
        ratingPanel = new javax.swing.JPanel();

        classLabel = new javax.swing.JLabel("Search class / discipline / schedule:");
        issueLabel = new javax.swing.JLabel("Search issue / location / status:");
        ratingLabel = new javax.swing.JLabel("Search rating / student / class / comment:");
        txtClassSearch = new javax.swing.JTextField();
        txtIssueSearch = new javax.swing.JTextField();
        txtRatingSearch = new javax.swing.JTextField();

        btnSearchClass = new javax.swing.JButton("Search");
        btnRefreshClass = new javax.swing.JButton("Show All");
        btnAddClass = new javax.swing.JButton("Add Class");
        btnUpdateClass = new javax.swing.JButton("Update");
        btnCancelClass = new javax.swing.JButton("Cancel Class");
        btnSearchIssue = new javax.swing.JButton("Search");
        btnRefreshIssue = new javax.swing.JButton("Show All");
        btnAddIssue = new javax.swing.JButton("Report Problem");
        btnUpdateIssue = new javax.swing.JButton("Update");
        btnDeleteIssue = new javax.swing.JButton("Delete");
        btnSearchRating = new javax.swing.JButton("Search");
        btnRefreshRating = new javax.swing.JButton("Show All");
        btnLogout = new javax.swing.JButton("Logout");

        classModel = new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Class ID", "Instructor ID", "Discipline", "Schedule", "Capacity", "Fee (RM)", "Status"}
        ) { public boolean isCellEditable(int row, int column) { return false; } };
        issueModel = new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Issue ID", "Location / Item", "Description", "Status", "Reported Date"}
        ) { public boolean isCellEditable(int row, int column) { return false; } };
        ratingModel = new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Rating ID", "Student ID", "Class ID", "Score", "Comment"}
        ) { public boolean isCellEditable(int row, int column) { return false; } };
        tblClasses = new javax.swing.JTable();
        tblClasses.setModel(classModel);
        tblClasses.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblClasses.setAutoCreateRowSorter(true);
        tblIssues = new javax.swing.JTable();
        tblIssues.setModel(issueModel);
        tblIssues.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblIssues.setAutoCreateRowSorter(true);
        tblRatings = new javax.swing.JTable();
        tblRatings.setModel(ratingModel);
        tblRatings.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblRatings.setAutoCreateRowSorter(true);
        classScroll = new javax.swing.JScrollPane();
        issueScroll = new javax.swing.JScrollPane();
        ratingScroll = new javax.swing.JScrollPane();
        classScroll.setViewportView(tblClasses);
        issueScroll.setViewportView(tblIssues);
        ratingScroll.setViewportView(tblRatings);
        classScroll.setBorder(javax.swing.BorderFactory.createTitledBorder("Class Schedule"));
        issueScroll.setBorder(javax.swing.BorderFactory.createTitledBorder("Facility Issues"));
        ratingScroll.setBorder(javax.swing.BorderFactory.createTitledBorder("Instructor Ratings"));

        // Class Schedule tab - all visible components are managed by the GUI form layout.
        javax.swing.GroupLayout classPanelLayout = new javax.swing.GroupLayout(classPanel);
        classPanel.setLayout(classPanelLayout);
        classPanelLayout.setHorizontalGroup(
            classPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(classPanelLayout.createSequentialGroup().addGap(18)
                .addGroup(classPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(classPanelLayout.createSequentialGroup().addComponent(classLabel).addGap(12)
                        .addComponent(txtClassSearch, 0, 220, Short.MAX_VALUE).addGap(12)
                        .addComponent(btnSearchClass).addGap(8).addComponent(btnRefreshClass))
                    .addComponent(classScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 920, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, classPanelLayout.createSequentialGroup()
                        .addComponent(btnAddClass).addGap(8).addComponent(btnUpdateClass).addGap(8).addComponent(btnCancelClass)))
                .addGap(18))
        );
        classPanelLayout.setVerticalGroup(
            classPanelLayout.createSequentialGroup().addGap(18)
                .addGroup(classPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(classLabel).addComponent(txtClassSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchClass).addComponent(btnRefreshClass))
                .addGap(12).addComponent(classScroll, 0, 390, Short.MAX_VALUE)
                .addGap(12).addGroup(classPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddClass).addComponent(btnUpdateClass).addComponent(btnCancelClass)).addGap(18)
        );

        // Facility Problem tab.
        javax.swing.GroupLayout issuePanelLayout = new javax.swing.GroupLayout(issuePanel);
        issuePanel.setLayout(issuePanelLayout);
        issuePanelLayout.setHorizontalGroup(
            issuePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(issuePanelLayout.createSequentialGroup().addGap(18)
                .addGroup(issuePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(issuePanelLayout.createSequentialGroup().addComponent(issueLabel).addGap(12)
                        .addComponent(txtIssueSearch, 0, 220, Short.MAX_VALUE).addGap(12)
                        .addComponent(btnSearchIssue).addGap(8).addComponent(btnRefreshIssue))
                    .addComponent(issueScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 920, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, issuePanelLayout.createSequentialGroup()
                        .addComponent(btnAddIssue).addGap(8).addComponent(btnUpdateIssue).addGap(8).addComponent(btnDeleteIssue)))
                .addGap(18))
        );
        issuePanelLayout.setVerticalGroup(
            issuePanelLayout.createSequentialGroup().addGap(18)
                .addGroup(issuePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(issueLabel).addComponent(txtIssueSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchIssue).addComponent(btnRefreshIssue))
                .addGap(12).addComponent(issueScroll, 0, 390, Short.MAX_VALUE)
                .addGap(12).addGroup(issuePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddIssue).addComponent(btnUpdateIssue).addComponent(btnDeleteIssue)).addGap(18)
        );

        // Instructor Rating tab.
        javax.swing.GroupLayout ratingPanelLayout = new javax.swing.GroupLayout(ratingPanel);
        ratingPanel.setLayout(ratingPanelLayout);
        ratingPanelLayout.setHorizontalGroup(
            ratingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ratingPanelLayout.createSequentialGroup().addGap(18)
                .addGroup(ratingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ratingPanelLayout.createSequentialGroup().addComponent(ratingLabel).addGap(12)
                        .addComponent(txtRatingSearch, 0, 220, Short.MAX_VALUE).addGap(12)
                        .addComponent(btnSearchRating).addGap(8).addComponent(btnRefreshRating))
                    .addComponent(ratingScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 920, Short.MAX_VALUE))
                .addGap(18))
        );
        ratingPanelLayout.setVerticalGroup(
            ratingPanelLayout.createSequentialGroup().addGap(18)
                .addGroup(ratingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ratingLabel).addComponent(txtRatingSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchRating).addComponent(btnRefreshRating))
                .addGap(12).addComponent(ratingScroll, 0, 420, Short.MAX_VALUE).addGap(18)
        );

        tabs.addTab("Manage Class Schedule", classPanel);
        tabs.addTab("Issue Facility Problem", issuePanel);
        tabs.addTab("View Rating", ratingPanel);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup().addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                .addComponent(tabs, javax.swing.GroupLayout.DEFAULT_SIZE, 1000, Short.MAX_VALUE).addComponent(btnLogout)).addGap(12)));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(12)
            .addComponent(tabs, javax.swing.GroupLayout.DEFAULT_SIZE, 570, Short.MAX_VALUE).addGap(8)
            .addComponent(btnLogout).addGap(8));

        btnSearchClass.addActionListener(e -> loadClasses(txtClassSearch.getText()));
        btnRefreshClass.addActionListener(e -> { txtClassSearch.setText(""); loadClasses(""); });
        btnAddClass.addActionListener(e -> addClass());
        btnUpdateClass.addActionListener(e -> updateClass());
        btnCancelClass.addActionListener(e -> cancelClass());
        btnSearchIssue.addActionListener(e -> loadIssues(txtIssueSearch.getText()));
        btnRefreshIssue.addActionListener(e -> { txtIssueSearch.setText(""); loadIssues(""); });
        btnAddIssue.addActionListener(e -> addIssue());
        btnUpdateIssue.addActionListener(e -> updateIssue());
        btnDeleteIssue.addActionListener(e -> deleteIssue());
        btnSearchRating.addActionListener(e -> loadRatings(txtRatingSearch.getText()));
        btnRefreshRating.addActionListener(e -> { txtRatingSearch.setText(""); loadRatings(""); });
        btnLogout.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Self Defence Academy - Instructor Dashboard");
        setMinimumSize(new java.awt.Dimension(1000, 620));
        pack();
    }
    // </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JPanel classPanel, issuePanel, ratingPanel;
    private javax.swing.JLabel classLabel, issueLabel, ratingLabel;
    private javax.swing.JTextField txtClassSearch, txtIssueSearch, txtRatingSearch;
    private javax.swing.JButton btnSearchClass, btnRefreshClass, btnAddClass, btnUpdateClass, btnCancelClass;
    private javax.swing.JButton btnSearchIssue, btnRefreshIssue, btnAddIssue, btnUpdateIssue, btnDeleteIssue;
    private javax.swing.JButton btnSearchRating, btnRefreshRating, btnLogout;
    private javax.swing.JScrollPane classScroll, issueScroll, ratingScroll;
    private javax.swing.JTable tblClasses, tblIssues, tblRatings;
    // End of variables declaration//GEN-END:variables

    private DefaultTableModel model(String... cols) { return new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} }; }
    private JTable table(DefaultTableModel m) { JTable t=new JTable(m); t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); t.setAutoCreateRowSorter(true); return t; }
    private void refreshAll(){ loadClasses(""); loadIssues(""); loadRatings(""); }
    private void loadClasses(String q){
        classModel.setRowCount(0);
        List<TrainingClass> rows = q == null || q.trim().isEmpty()
                ? service.getClassesByInstructor(instructor.getId())
                : service.searchClasses(instructor.getId(), q);
        for (TrainingClass c : rows) {
            classModel.addRow(new Object[]{c.getClassId(), c.getId(), c.getDiscipline(),
                c.getSchedule(), c.getCapacity(), c.getFee(), c.getStatus()});
        }
    }
    private void loadIssues(String q){ issueModel.setRowCount(0); for(FacilityIssue x:service.searchIssues(instructor.getId(),q)) issueModel.addRow(new Object[]{x.getIssueId(),x.getLocationOrItem(),x.getDescription(),x.getStatus(),x.getReportedDate()}); }
    private void loadRatings(){ loadRatings(""); }
    private void loadRatings(String keyword){
        ratingModel.setRowCount(0);
        List<Rating> list = service.searchRatings(instructor.getId(), keyword);
        for (Rating r : list) {
            ratingModel.addRow(new Object[]{r.getRatingId(), r.getStudentId(), r.getClassId(), r.getScore(), r.getComment()});
        }
    }
    private int selected(JTable t){int r=t.getSelectedRow(); return r<0?-1:t.convertRowIndexToModel(r);}
    private void addClass(){
        JTextField discipline=new JTextField(), schedule=new JTextField(), capacity=new JTextField("15"), fee=new JTextField("50");
        Object[] f={"Discipline",discipline,"Schedule (yyyy-MM-dd HH:mm)",schedule,"Capacity",capacity,"Fee (RM)",fee};
        if(JOptionPane.showConfirmDialog(this,f,"Add Training Class",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)
            try { service.addClass(instructor.getId(), discipline.getText(), schedule.getText(), Integer.parseInt(capacity.getText()), Double.parseDouble(fee.getText())); loadClasses(""); }
            catch(Exception ex){error(ex);}
    }
    private void updateClass(){
        int r=selected(tblClasses); if(r<0){warn();return;}
        String id=String.valueOf(classModel.getValueAt(r,0));
        JTextField d=new JTextField(String.valueOf(classModel.getValueAt(r,2))), s=new JTextField(String.valueOf(classModel.getValueAt(r,3))), c=new JTextField(String.valueOf(classModel.getValueAt(r,4))), f=new JTextField(String.valueOf(classModel.getValueAt(r,5)));
        Object[] form={"Discipline",d,"Schedule (yyyy-MM-dd HH:mm)",s,"Capacity",c,"Fee (RM)",f};
        if(JOptionPane.showConfirmDialog(this,form,"Update Class",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)
            try{service.updateClass(id,instructor.getId(),d.getText(),s.getText(),Integer.parseInt(c.getText()),Double.parseDouble(f.getText()));loadClasses("");}
            catch(Exception ex){error(ex);}
    }
    
    private void cancelClass(){
        int r = selected(tblClasses);
        if (r < 0){
            warn();
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Cancel selected class? Students who booked it will have their bookings cancelled too.",
                "Confirm", JOptionPane.YES_NO_OPTION) == 0){
            try{
                int count = service.cancelClass(String.valueOf(classModel.getValueAt(r, 0)), instructor.getId());
                loadClasses("");
                JOptionPane.showMessageDialog(this, "Class cancelled. " + count + " booking(s) cancelled.");
            } catch (Exception ex){
                error(ex);
            }
        }
    }
    
    private void addIssue(){JTextField loc=new JTextField(), desc=new JTextField();Object[] f={"Location / Item",loc,"Description",desc};if(JOptionPane.showConfirmDialog(this,f,"Report Facility Problem",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)try{service.addIssue(instructor.getId(),loc.getText(),desc.getText());loadIssues("");}catch(Exception ex){error(ex);} }
    private void updateIssue(){int r=selected(tblIssues);if(r<0){warn();return;}String id=String.valueOf(issueModel.getValueAt(r,0));if(!"PENDING".equals(String.valueOf(issueModel.getValueAt(r,3)))){JOptionPane.showMessageDialog(this,"Only PENDING issues can be edited. Facilities Officer manages issue status.");return;}JTextField loc=new JTextField(String.valueOf(issueModel.getValueAt(r,1))),desc=new JTextField(String.valueOf(issueModel.getValueAt(r,2)));Object[] f={"Location / Item",loc,"Description",desc};if(JOptionPane.showConfirmDialog(this,f,"Update Facility Problem",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)try{service.updateIssue(id,instructor.getId(),loc.getText(),desc.getText());loadIssues("");}catch(Exception ex){error(ex);} }
    private void deleteIssue(){int r=selected(tblIssues);if(r<0){warn();return;}if(JOptionPane.showConfirmDialog(this,"Delete selected issue?","Confirm",JOptionPane.YES_NO_OPTION)==0)try{service.deleteIssue(String.valueOf(issueModel.getValueAt(r,0)),instructor.getId());loadIssues("");}catch(Exception ex){error(ex);} }
    private void warn(){JOptionPane.showMessageDialog(this,"Please select a row first.");} private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Operation Failed",JOptionPane.ERROR_MESSAGE);}
}
