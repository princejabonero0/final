/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package user;

import forms.LoginForm;
import config.config;
import config.Session;
import javax.swing.*;
import java.sql.*;

public class UserProfile extends javax.swing.JFrame {

    private String userEmail;
    private int    userId;
    private boolean profileExists = false;

    public UserProfile(String email) {
        if (!Session.isLoggedIn()) {
            new LoginForm().setVisible(true);
            dispose();
            return;
        }
        this.userEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - My Profile");
        loadUserInfo();
        loadProfileData();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtLastDonation = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        txtDOB = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtAddress = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        btnUpdateProfile = new javax.swing.JButton();
        chkActive = new javax.swing.JCheckBox();
        cmbBloodType = new javax.swing.JComboBox<>();
        cmbGender = new javax.swing.JComboBox<>();
        jPanel8 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 204, 204));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(128, 5, 5));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("My Profile");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 20, -1, -1));

        lblWelcome.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("Welcome back!");
        jPanel2.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 70, -1, -1));

        btnLogout.setText("LOGOUT");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        jPanel2.add(btnLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 40, -1, -1));

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        jPanel2.add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(675, 40, 90, -1));

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel12.setText("jLabel1");
        jPanel2.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 110));

        jPanel3.setBackground(new java.awt.Color(255, 238, 238));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel3.setText("Personal Information");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel4.setText("Full Name:");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));
        jPanel3.add(txtLastDonation, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 220, 310, -1));

        jLabel5.setText("Blood Type:");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, -1, -1));
        jPanel3.add(txtFullName, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, 330, -1));

        jLabel6.setText("Phone Number:");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 190, -1, -1));

        jLabel7.setText("Date of Birth:");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 260, -1, -1));
        jPanel3.add(txtPhone, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 220, 330, -1));
        jPanel3.add(txtDOB, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 290, 330, -1));

        jLabel8.setText("Gender:");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 50, -1, -1));

        jLabel9.setText("Address:");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 120, -1, -1));
        jPanel3.add(txtAddress, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 150, 310, 30));

        jLabel10.setText("Last Donation:");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 190, -1, -1));

        btnUpdateProfile.setText("Update Profile");
        btnUpdateProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateProfileActionPerformed(evt);
            }
        });
        jPanel3.add(btnUpdateProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 340, -1, -1));

        chkActive.setText("Active Donor");
        jPanel3.add(chkActive, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 290, -1, -1));

        cmbBloodType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-" }));
        cmbBloodType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbBloodTypeActionPerformed(evt);
            }
        });
        jPanel3.add(cmbBloodType, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 330, -1));

        cmbGender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Male", "Female" }));
        jPanel3.add(cmbGender, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 80, 310, -1));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 130, 760, 390));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 20, -1, -1));

        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents


    private void loadUserInfo() {
        try {
            Connection conn = new config().connectDB();
            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT id, name, email FROM users WHERE email = ?");
            pstmt.setString(1, userEmail);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                userId = rs.getInt("id");
                lblWelcome.setText("Welcome, " + rs.getString("name") + "!");
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading user info: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadProfileData() {
        try {
            Connection conn = new config().connectDB();
            // Ensure profiles table exists
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS profiles (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER UNIQUE, " +
                "full_name TEXT, blood_type TEXT, phone TEXT, address TEXT, " +
                "date_of_birth TEXT, gender TEXT, last_donation_date TEXT, is_active INTEGER DEFAULT 0, " +
                "FOREIGN KEY (user_id) REFERENCES users(id))");

            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT * FROM profiles WHERE user_id = ?");
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                profileExists = true;
                txtFullName.setText(safe(rs.getString("full_name")));
                txtPhone.setText(safe(rs.getString("phone")));
                txtAddress.setText(safe(rs.getString("address")));
                txtDOB.setText(safe(rs.getString("date_of_birth")));
                txtLastDonation.setText(safe(rs.getString("last_donation_date")));
                chkActive.setSelected(rs.getInt("is_active") == 1);
                String bt = rs.getString("blood_type");
                if (bt != null && !bt.isEmpty()) cmbBloodType.setSelectedItem(bt);
                String gen = rs.getString("gender");
                if (gen != null && !gen.isEmpty()) cmbGender.setSelectedItem(gen);
            } else {
                profileExists = false;
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading profile: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String safe(String s) { return s != null ? s : ""; }


    private void btnUpdateProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateProfileActionPerformed
         if (txtFullName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your full name!",
                "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (txtPhone.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your phone number!",
                "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (!txtPhone.getText().matches("^[0-9]{10,11}$")) {
            JOptionPane.showMessageDialog(this, "Phone number must be 10-11 digits!",
                "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (txtAddress.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your address!",
                "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (!txtDOB.getText().trim().isEmpty() && !txtDOB.getText().matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this, "Date of birth must be YYYY-MM-DD format!",
                "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (!txtLastDonation.getText().trim().isEmpty() && !txtLastDonation.getText().matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this, "Last donation date must be YYYY-MM-DD format!",
                "Validation Error", JOptionPane.ERROR_MESSAGE); return;
        }

        try {
            Connection conn = new config().connectDB();
            String sql;
            PreparedStatement pstmt;

            if (profileExists) {
                sql = "UPDATE profiles SET full_name=?, blood_type=?, phone=?, address=?, " +
                      "date_of_birth=?, gender=?, last_donation_date=?, is_active=? WHERE user_id=?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, txtFullName.getText().trim());
                pstmt.setString(2, cmbBloodType.getSelectedItem().toString());
                pstmt.setString(3, txtPhone.getText().trim());
                pstmt.setString(4, txtAddress.getText().trim());
                pstmt.setString(5, txtDOB.getText().trim().isEmpty() ? null : txtDOB.getText().trim());
                pstmt.setString(6, cmbGender.getSelectedItem().toString());
                pstmt.setString(7, txtLastDonation.getText().trim().isEmpty() ? null : txtLastDonation.getText().trim());
                pstmt.setInt(8, chkActive.isSelected() ? 1 : 0);
                pstmt.setInt(9, userId);
            } else {
                sql = "INSERT INTO profiles (user_id, full_name, blood_type, phone, address, " +
                      "date_of_birth, gender, last_donation_date, is_active) VALUES (?,?,?,?,?,?,?,?,?)";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                pstmt.setString(2, txtFullName.getText().trim());
                pstmt.setString(3, cmbBloodType.getSelectedItem().toString());
                pstmt.setString(4, txtPhone.getText().trim());
                pstmt.setString(5, txtAddress.getText().trim());
                pstmt.setString(6, txtDOB.getText().trim().isEmpty() ? null : txtDOB.getText().trim());
                pstmt.setString(7, cmbGender.getSelectedItem().toString());
                pstmt.setString(8, txtLastDonation.getText().trim().isEmpty() ? null : txtLastDonation.getText().trim());
                pstmt.setInt(9, chkActive.isSelected() ? 1 : 0);
            }
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile updated successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            pstmt.close(); conn.close();
            loadProfileData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating profile: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
                                                    
    }//GEN-LAST:event_btnUpdateProfileActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Session.logout();
            new LoginForm().setVisible(true);
            this.dispose();}
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void cmbBloodTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbBloodTypeActionPerformed

    }//GEN-LAST:event_cmbBloodTypeActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        UserDashboard ud = new UserDashboard(userEmail);
        ud.setVisible(true);
        this.dispose();    }//GEN-LAST:event_btnBackActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new UserProfile("user@email.com").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnUpdateProfile;
    private javax.swing.JCheckBox chkActive;
    private javax.swing.JComboBox<String> cmbBloodType;
    private javax.swing.JComboBox<String> cmbGender;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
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
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtDOB;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtLastDonation;
    private javax.swing.JTextField txtPhone;
    // End of variables declaration//GEN-END:variables
}
