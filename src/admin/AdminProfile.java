/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package admin;

import forms.LoginForm;
import config.config;
import config.Session;
import javax.swing.*;
import java.sql.*;

public class AdminProfile extends javax.swing.JFrame {

    private String adminEmail;
    private int    adminId;
    private String adminName;
    private boolean profileExists = false;

    public AdminProfile(String email) {
        if (!Session.requireLogin(null)) { dispose(); return; }
        this.adminEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - Admin Profile");
        loadAdminInfo();
        loadAdminProfile();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        btnUpdateProfile = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        txtEmail = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        txtDepartment = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(700, 550));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(128, 5, 5));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Admin Profile");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 20, -1, -1));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Manage your Admin Account");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 70, -1, -1));

        btnLogout.setBackground(new java.awt.Color(0, 51, 255));
        btnLogout.setText("LOGOUT");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        jPanel1.add(btnLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 40, -1, -1));

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        jPanel1.add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 40, -1, -1));

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel9.setText("jLabel1");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 100));

        jPanel3.setBackground(new java.awt.Color(255, 204, 204));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnUpdateProfile.setBackground(new java.awt.Color(0, 102, 255));
        btnUpdateProfile.setText("UPDATE PROFILE");
        btnUpdateProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateProfileActionPerformed(evt);
            }
        });
        jPanel3.add(btnUpdateProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 450, 860, 40));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 20, -1, -1));

        jPanel3.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        jPanel2.setBackground(new java.awt.Color(255, 238, 238));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 0, 51)));
        jPanel2.setPreferredSize(new java.awt.Dimension(900, 600));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel2.add(txtEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 110, 370, 40));

        jLabel7.setText("Email:");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 70, -1, -1));

        jLabel5.setText("Phone Number:");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 170, -1, -1));
        jPanel2.add(txtPhone, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 200, 370, 40));
        jPanel2.add(txtDepartment, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 200, 380, 40));

        jLabel4.setText("Department:");
        jPanel2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, -1, -1));

        jLabel6.setText("Full Name:");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));
        jPanel2.add(txtFullName, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 380, 40));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 20)); // NOI18N
        jLabel3.setText("Admin Information");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jPanel3.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 860, 290));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnUpdateProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateProfileActionPerformed
        if (txtFullName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your full name!",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!txtPhone.getText().trim().isEmpty() &&
                !txtPhone.getText().matches("^[0-9]{10,11}$")) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid phone number (10-11 digits)!",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection conn = new config().connectDB();
            // Ensure table exists
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS admin_profiles (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER UNIQUE, full_name TEXT, phone TEXT, department TEXT, " +
                "FOREIGN KEY (user_id) REFERENCES users(id))");

            String sql;
            PreparedStatement pstmt;
            if (profileExists) {
                sql = "UPDATE admin_profiles SET full_name=?, phone=?, department=? WHERE user_id=?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, txtFullName.getText().trim());
                pstmt.setString(2, txtPhone.getText().trim());
                pstmt.setString(3, txtDepartment.getText().trim());
                pstmt.setInt(4, adminId);
            } else {
                sql = "INSERT INTO admin_profiles (user_id, full_name, phone, department) VALUES (?,?,?,?)";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, adminId);
                pstmt.setString(2, txtFullName.getText().trim());
                pstmt.setString(3, txtPhone.getText().trim());
                pstmt.setString(4, txtDepartment.getText().trim());
            }
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile updated successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            pstmt.close(); conn.close();
            loadAdminProfile();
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

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        AdminDashboard ad = new AdminDashboard(adminEmail);
        ad.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnBackActionPerformed
    private void loadAdminInfo() {
        try {
            Connection conn = new config().connectDB();
            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT id, name, email FROM users WHERE email = ?");
            pstmt.setString(1, adminEmail);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                adminId   = rs.getInt("id");
                adminName = rs.getString("name");
                txtFullName.setText(adminName);
                txtEmail.setText(adminEmail);
                txtEmail.setEditable(false); // email is read-only
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading admin info: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAdminProfile() {
       
        try {
            Connection conn = new config().connectDB();
            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT * FROM admin_profiles WHERE user_id = ?");
            pstmt.setInt(1, adminId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                profileExists = true;
                String name = rs.getString("full_name");
                if (name != null && !name.isEmpty()) txtFullName.setText(name);
                txtPhone.setText(rs.getString("phone")      != null ? rs.getString("phone")      : "");
                txtDepartment.setText(rs.getString("department") != null ? rs.getString("department") : "");
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (SQLException e) {
            System.out.println("Admin profiles table may not exist yet: " + e.getMessage());
        }
    }
    /**
     * @param args the command line arguments
     */
   public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new AdminProfile("admin@saveablood.com").setVisible(true));
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnUpdateProfile;
    private javax.swing.JLabel jLabel1;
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
    private javax.swing.JTextField txtDepartment;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtPhone;
    // End of variables declaration//GEN-END:variables
}
