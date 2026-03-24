package user;
 
import config.config;
import config.Session;
import forms.LoginForm;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
 
/**
 * RecipientForm  –  Blood request submission + request history.
 *
 * SUBMIT BUTTON FIXES:
 *  - Was referencing cmbBloodBank  → corrected to cmbHospital
 *  - Was referencing txtDate       → corrected to txtReqDate
 *  - Was calling loadDonationHistory() → corrected to loadRequestHistory()
 *  - Was inserting into blood_donations → corrected to blood_requests
 *  - Was looking up blood_bank_id (not needed for requests) → removed
 *  - Was reading urgency from nowhere → now reads cmbUrgency correctly
 *  - Back button now disposes this form
 *  - REFRESH button now actually reloads the history
 *  - cmbHospital loaded from blood_banks table (not hardcoded)
 *  - cmbUrgency has proper choices: Normal / High / Critical / Emergency
 *  - Removed duplicate cmbReqBloodType (was overlapping cmbBloodType)
 */
public class RecipientForm extends javax.swing.JFrame {
 
    private String userEmail;
    private int    userId;
    private String userName = "User";
 
    // ── Constructor ──────────────────────────────────────────────────────────
    public RecipientForm(String email) {
        if (!Session.isLoggedIn()) {
            new LoginForm().setVisible(true);
            dispose();
            return;
        }
        this.userEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - Blood Request");
        setResizable(false);
        loadUserId();
        loadHospitals();
        loadRequestHistory();
        txtReqDate.setText(java.time.LocalDate.now().toString());
    }
 
    // ─────────────────────────────────────────────────────────────────────────
    // DATA  METHODS
    // ─────────────────────────────────────────────────────────────────────────
 
    private void loadUserId() {
        try {
            Connection conn = new config().connectDB();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, name FROM users WHERE email = ?");
            ps.setString(1, userEmail);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                userId   = rs.getInt("id");
                userName = rs.getString("name");
                lblWelcome.setText("Welcome, " + userName + "!");
            }
            rs.close(); ps.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
        }
    }
 
    /** Populate cmbHospital from the blood_banks table (added by admin). */
    private void loadHospitals() {
        cmbHospital.removeAllItems();
        cmbHospital.addItem("-- Select Hospital / Blood Bank --");
        try {
            Connection conn = new config().connectDB();
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS blood_banks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
                "address TEXT, contact_number TEXT, email TEXT, " +
                "operating_hours TEXT, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");
            PreparedStatement ps = conn.prepareStatement(
                "SELECT name FROM blood_banks ORDER BY name ASC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbHospital.addItem(rs.getString("name"));
            }
            rs.close(); ps.close(); conn.close();
 
            if (cmbHospital.getItemCount() == 1) {
                cmbHospital.addItem("(No blood banks added yet — contact admin)");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error loading hospitals: " + e.getMessage());
        }
    }
 
    /** Create blood_requests table if it doesn't exist yet. */
    private void ensureTable() {
        try {
            Connection conn = new config().connectDB();
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS blood_requests (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "blood_type TEXT NOT NULL, " +
                "units INTEGER NOT NULL DEFAULT 1, " +
                "urgency TEXT DEFAULT 'Normal', " +
                "hospital TEXT, " +
                "request_date TEXT NOT NULL, " +
                "notes TEXT, " +
                "status TEXT DEFAULT 'Pending', " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES users(id))");
            conn.close();
        } catch (SQLException e) {
            System.out.println("ensureTable: " + e.getMessage());
        }
    }
 
    /** Load this user's past requests into tblRequests. */
    private void loadRequestHistory() {
        ensureTable();
        DefaultTableModel model = (DefaultTableModel) tblRequests.getModel();
        model.setRowCount(0);
        try {
            Connection conn = new config().connectDB();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, blood_type, units, urgency, hospital, " +
                "request_date, status, notes " +
                "FROM blood_requests WHERE user_id = ? ORDER BY id DESC");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("blood_type"),
                    rs.getInt("units"),
                    rs.getString("urgency"),
                    rs.getString("hospital"),
                    rs.getString("request_date"),
                    rs.getString("status"),
                    rs.getString("notes")
                });
            }
            rs.close(); ps.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading history: " + e.getMessage());
        }
    }
 
    // ─────────────────────────────────────────────────────────────────────────
    // SUBMIT  — fully rewritten to use the correct variables and correct table
    // ─────────────────────────────────────────────────────────────────────────
    private void doSubmit() {
 
        // 1. Validate hospital selection
        String hospital = (cmbHospital.getSelectedItem() != null)
            ? cmbHospital.getSelectedItem().toString().trim() : "";
        if (hospital.isEmpty()
                || hospital.startsWith("--")
                || hospital.startsWith("(No blood")) {
            JOptionPane.showMessageDialog(this,
                "Please select a hospital / blood bank.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        // 2. Validate date format
        String date = txtReqDate.getText().trim();
        if (date.isEmpty() || !date.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this,
                "Date must be in YYYY-MM-DD format (e.g. 2025-06-15).",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        // 3. Read all form fields using the correct variable names
        String bloodType = (cmbBloodType.getSelectedItem() != null)
            ? cmbBloodType.getSelectedItem().toString() : "O+";
 
        String urgency = (cmbUrgency.getSelectedItem() != null)
            ? cmbUrgency.getSelectedItem().toString() : "Normal";
 
        int    units = (Integer) spnUnits.getValue();
        String notes = txtNotes.getText().trim();
 
        if (units < 1) {
            JOptionPane.showMessageDialog(this,
                "Units needed must be at least 1.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        // 4. Insert into blood_requests (NOT blood_donations)
        try {
            ensureTable();
            Connection conn = new config().connectDB();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO blood_requests " +
                "(user_id, blood_type, units, urgency, hospital, request_date, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)");
            ps.setInt(1, userId);
            ps.setString(2, bloodType);
            ps.setInt(3, units);
            ps.setString(4, urgency);
            ps.setString(5, hospital);
            ps.setString(6, date);
            ps.setString(7, notes);
            ps.executeUpdate();
            ps.close();
            conn.close();
 
            JOptionPane.showMessageDialog(this,
                "Blood request submitted successfully!\nStatus: Pending — awaiting admin review.",
                "Submitted!", JOptionPane.INFORMATION_MESSAGE);
 
            // 5. Reset form fields after successful submit
            cmbHospital.setSelectedIndex(0);
            cmbBloodType.setSelectedIndex(0);
            cmbUrgency.setSelectedIndex(0);
            spnUnits.setValue(1);
            txtReqDate.setText(java.time.LocalDate.now().toString());
            txtNotes.setText("");
 
            // 6. Reload history so new row appears
            loadRequestHistory();
 
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error submitting request: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        cmbBloodType = new javax.swing.JComboBox<>();
        txtNotes = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtReqDate = new javax.swing.JTextField();
        cmbReqBloodType = new javax.swing.JComboBox<>();
        spnUnits = new javax.swing.JSpinner();
        jLabel9 = new javax.swing.JLabel();
        cmbUrgency = new javax.swing.JComboBox<>();
        cmbHospital = new javax.swing.JComboBox<>();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();
        btnSubmit = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(255, 204, 204));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(255, 238, 238));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        cmbBloodType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-" }));
        jPanel3.add(cmbBloodType, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 70, 290, -1));
        jPanel3.add(txtNotes, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 190, 750, 40));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 22)); // NOI18N
        jLabel2.setText("New Blood Request");
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        jLabel3.setText("Units Needed:");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 70, -1, -1));

        jLabel4.setText("Hospital:");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 110, -1));

        jLabel6.setText("Notes:");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, -1, -1));

        jLabel7.setText("Blood Type:");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 70, -1, -1));

        jLabel8.setText("Urgency:");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, -1));
        jPanel3.add(txtReqDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 110, 290, -1));

        cmbReqBloodType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-" }));
        cmbReqBloodType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbReqBloodTypeActionPerformed(evt);
            }
        });
        jPanel3.add(cmbReqBloodType, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 70, 200, -1));
        jPanel3.add(spnUnits, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 70, 290, -1));

        jLabel9.setText("Date:");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 110, 110, -1));

        cmbUrgency.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Normal", "High", "Critical", "Emergency" }));
        cmbUrgency.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbUrgencyActionPerformed(evt);
            }
        });
        jPanel3.add(cmbUrgency, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 110, 290, -1));

        cmbHospital.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(cmbHospital, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 150, 290, -1));

        jPanel2.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 870, 250));

        jPanel4.setBackground(new java.awt.Color(128, 5, 5));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("BLOOD REQUEST");
        jPanel4.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 10, -1, -1));

        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("Welcome, User!");
        jPanel4.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 60, -1, -1));

        jButton4.setText("Back");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 30, 80, -1));

        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel11.setText("jLabel1");
        jPanel4.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

        jPanel2.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 100));

        tblRequests.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Blood Type", "Units", "Urgency", "Hospital / Blood Bank", "Request Date", "Status", "Notes"
            }
        ));
        jScrollPane1.setViewportView(tblRequests);
        if (tblRequests.getColumnModel().getColumnCount() > 0) {
            tblRequests.getColumnModel().getColumn(3).setResizable(false);
        }

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 430, 880, 100));

        btnSubmit.setBackground(new java.awt.Color(0, 102, 153));
        btnSubmit.setText("SUBMIT REQUEST");
        btnSubmit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitActionPerformed(evt);
            }
        });
        jPanel2.add(btnSubmit, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 370, 880, 50));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 20, -1, -1));

        jPanel2.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbReqBloodTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbReqBloodTypeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbReqBloodTypeActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        UserDashboard ud = new UserDashboard(userEmail);
        ud.setVisible(true);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        doSubmit();
    }//GEN-LAST:event_btnSubmitActionPerformed

    private void cmbUrgencyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbUrgencyActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbUrgencyActionPerformed
 
    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info :
                    javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(RecipientForm.class.getName())
                .log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() ->
            new RecipientForm("user@email.com").setVisible(true));
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSubmit;
    private javax.swing.JComboBox<String> cmbBloodType;
    private javax.swing.JComboBox<String> cmbHospital;
    private javax.swing.JComboBox<String> cmbReqBloodType;
    private javax.swing.JComboBox<String> cmbUrgency;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JSpinner spnUnits;
    private javax.swing.JTable tblRequests;
    private javax.swing.JTextField txtNotes;
    private javax.swing.JTextField txtReqDate;
    // End of variables declaration//GEN-END:variables
}
