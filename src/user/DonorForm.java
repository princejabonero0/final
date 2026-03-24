package user;

import config.config;
import config.Session;
import forms.LoginForm;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

/**
 * DonorForm – Blood donation submission + donation history table.
 * Mirrors the layout style of RecipientForm (separate dedicated page).
 */
public class DonorForm extends javax.swing.JFrame {

    private String userEmail;
    private int    userId;
    private String userName = "User";

    public DonorForm(String email) {
        if (!Session.isLoggedIn()) {
            new LoginForm().setVisible(true);
            dispose();
            return;
        }
        this.userEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - Blood Donation");
        setResizable(false);
        loadUserId();
        loadBloodBanksCombo();
        loadDonationHistory();
        // Set today's date as placeholder
        txtDate.setText(java.time.LocalDate.now().toString());
    }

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

    private void loadBloodBanksCombo() {
        cmbBloodBank.removeAllItems();
        cmbBloodBank.addItem("-- Select Blood Bank --");
        try {
            Connection conn = new config().connectDB();
            ResultSet rs = conn.prepareStatement(
                "SELECT name FROM blood_banks ORDER BY name ASC").executeQuery();
            while (rs.next()) cmbBloodBank.addItem(rs.getString("name"));
            rs.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading blood banks: " + e.getMessage());
        }
    }

    private void loadDonationHistory() {
        DefaultTableModel model = (DefaultTableModel) tblDonations.getModel();
        model.setRowCount(0);
        try {
            Connection conn = new config().connectDB();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT d.id, b.name AS bank_name, d.blood_type, d.units, " +
                "d.donation_date, d.status, d.notes " +
                "FROM blood_donations d JOIN blood_banks b ON d.blood_bank_id = b.id " +
                "WHERE d.user_id = ? ORDER BY d.id DESC");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("bank_name"),
                    rs.getString("blood_type"),
                    rs.getInt("units"),
                    rs.getString("donation_date"),
                    rs.getString("status"),
                    rs.getString("notes")
                });
            }
            rs.close(); ps.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        cmbBloodType = new javax.swing.JComboBox<>();
        txtNotes = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cmbBloodBank = new javax.swing.JComboBox<>();
        txtDate = new javax.swing.JTextField();
        cmbReqBloodType = new javax.swing.JComboBox<>();
        spnUnits = new javax.swing.JSpinner();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDonations = new javax.swing.JTable();
        btnRefresh1 = new javax.swing.JButton();
        btnSubmit = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 204, 204));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(255, 238, 238));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        cmbBloodType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-" }));
        jPanel2.add(cmbBloodType, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 70, 290, -1));
        jPanel2.add(txtNotes, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 150, 770, 50));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 22)); // NOI18N
        jLabel2.setText("New Blood Donation");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        jLabel3.setText("Units Needed:");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 70, -1, -1));

        jLabel4.setText("Donation Date:");
        jPanel2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 110, 110, -1));

        jLabel6.setText("Notes:");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, -1, -1));

        jLabel7.setText("Blood Type:");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 70, -1, -1));

        jLabel8.setText("Blood Bank:");
        jPanel2.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, -1));

        cmbBloodBank.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel2.add(cmbBloodBank, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 110, 290, -1));
        jPanel2.add(txtDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 110, 280, -1));

        cmbReqBloodType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-" }));
        cmbReqBloodType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbReqBloodTypeActionPerformed(evt);
            }
        });
        jPanel2.add(cmbReqBloodType, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 70, 200, -1));
        jPanel2.add(spnUnits, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 70, 280, -1));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 880, 210));

        jPanel3.setBackground(new java.awt.Color(128, 5, 5));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("BLOOD DONATION");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 10, -1, -1));

        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("Welcome, User!");
        jPanel3.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 60, -1, -1));

        jButton4.setText("Back");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel3.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 30, 80, -1));

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel10.setText("jLabel1");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 100));

        tblDonations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Blood Bank", "Blood Type", "Units", "Date", "Status", "Notes"
            }
        ));
        jScrollPane1.setViewportView(tblDonations);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 390, 880, 80));

        btnRefresh1.setText("REFRESH");
        btnRefresh1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefresh1ActionPerformed(evt);
            }
        });
        jPanel1.add(btnRefresh1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 480, 130, 40));

        btnSubmit.setBackground(new java.awt.Color(0, 102, 153));
        btnSubmit.setText("SUBMIT DONATION");
        btnSubmit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitActionPerformed(evt);
            }
        });
        jPanel1.add(btnSubmit, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 330, 880, 50));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 20, -1, -1));

        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        UserDashboard ud = new UserDashboard(userEmail);
        ud.setVisible(true);
        this.dispose();    }//GEN-LAST:event_jButton4ActionPerformed

    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
         String selectedBank = cmbBloodBank.getSelectedItem() != null
            ? cmbBloodBank.getSelectedItem().toString() : "";
        if (selectedBank.isEmpty() || selectedBank.equals("-- Select Blood Bank --")) {
            JOptionPane.showMessageDialog(this, "Please select a blood bank.",
                "Validation", JOptionPane.WARNING_MESSAGE); return;
        }
        String date = txtDate.getText().trim();
        if (date.isEmpty() || !date.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this,
                "Date must be YYYY-MM-DD format (e.g. 2025-06-15).",
                "Validation", JOptionPane.WARNING_MESSAGE); return;
        }
        String bloodType = cmbBloodType.getSelectedItem().toString();
        int    units     = (Integer) spnUnits.getValue();
        String notes     = txtNotes.getText().trim();

        try {
            Connection conn = new config().connectDB();
            PreparedStatement bankPs = conn.prepareStatement(
                "SELECT id FROM blood_banks WHERE name = ?");
            bankPs.setString(1, selectedBank);
            ResultSet bankRs = bankPs.executeQuery();
            if (!bankRs.next()) {
                JOptionPane.showMessageDialog(this, "Blood bank not found. Please refresh.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                bankRs.close(); bankPs.close(); conn.close(); return;
            }
            int bankId = bankRs.getInt("id");
            bankRs.close(); bankPs.close();

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO blood_donations (user_id, blood_bank_id, blood_type, units, donation_date, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?)");
            ps.setInt(1, userId); ps.setInt(2, bankId);
            ps.setString(3, bloodType); ps.setInt(4, units);
            ps.setString(5, date); ps.setString(6, notes);
            ps.executeUpdate(); ps.close(); conn.close();

            JOptionPane.showMessageDialog(this,
                "Donation submitted successfully!\nStatus: Pending — awaiting admin approval.",
                "Submitted!", JOptionPane.INFORMATION_MESSAGE);

            cmbBloodBank.setSelectedIndex(0);
            txtDate.setText(java.time.LocalDate.now().toString());
            txtNotes.setText("");
            loadDonationHistory();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSubmitActionPerformed

    

    private void btnRefresh1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefresh1ActionPerformed
        loadDonationHistory();    }//GEN-LAST:event_btnRefresh1ActionPerformed

    private void cmbReqBloodTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbReqBloodTypeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbReqBloodTypeActionPerformed

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(DonorForm.class.getName())
                .log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new DonorForm("user@email.com").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRefresh1;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JComboBox<String> cmbBloodBank;
    private javax.swing.JComboBox<String> cmbBloodType;
    private javax.swing.JComboBox<String> cmbReqBloodType;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel10;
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
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JSpinner spnUnits;
    private javax.swing.JTable tblDonations;
    private javax.swing.JTextField txtDate;
    private javax.swing.JTextField txtNotes;
    // End of variables declaration//GEN-END:variables
}
