package user;

import forms.LoginForm;
import config.Session;
import config.config;
import javax.swing.*;
import java.sql.*;

public class UserDashboard extends javax.swing.JFrame {

    private String userEmail;
    private String userName;

    public UserDashboard(String email) {
        if (!Session.isLoggedIn()) {
            new LoginForm().setVisible(true);
            dispose();
            return;
        }
        this.userEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - User Dashboard");
        loadUserInfo();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblWelcome1 = new javax.swing.JLabel();
        btnFindBloodBanks = new javax.swing.JButton();
        btnRequestBlood = new javax.swing.JButton();
        btnProfile = new javax.swing.JButton();
        btnRequest = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 204, 204));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(128, 5, 5));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("User Dashboard");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 20, -1, -1));

        lblWelcome.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("Welcome, User");
        jPanel2.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 70, -1, -1));

        btnLogout.setText("Logout");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        jPanel2.add(btnLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 40, -1, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel1.setText("jLabel1");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 100));

        jPanel3.setBackground(new java.awt.Color(255, 238, 238));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblWelcome1.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        lblWelcome1.setText("Quick Actions");
        jPanel3.add(lblWelcome1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        btnFindBloodBanks.setBackground(new java.awt.Color(255, 204, 204));
        btnFindBloodBanks.setText("Find Blood Banks");
        btnFindBloodBanks.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnFindBloodBanks.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFindBloodBanksActionPerformed(evt);
            }
        });
        jPanel3.add(btnFindBloodBanks, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 220, 260, 110));

        btnRequestBlood.setBackground(new java.awt.Color(255, 204, 204));
        btnRequestBlood.setText("Donate Blood");
        btnRequestBlood.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnRequestBlood.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestBloodActionPerformed(evt);
            }
        });
        jPanel3.add(btnRequestBlood, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 220, 270, 110));

        btnProfile.setBackground(new java.awt.Color(255, 204, 204));
        btnProfile.setText("My Profile");
        btnProfile.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProfileActionPerformed(evt);
            }
        });
        jPanel3.add(btnProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 80, 260, 110));

        btnRequest.setBackground(new java.awt.Color(255, 204, 204));
        btnRequest.setText("Request Blood");
        btnRequest.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnRequest.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestActionPerformed(evt);
            }
        });
        jPanel3.add(btnRequest, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 80, 270, 110));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 140, 740, 360));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 20, -1, -1));

        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Session.logout();
            new LoginForm().setVisible(true);
            this.dispose();
        }     // TODO add your handling code here:
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProfileActionPerformed
        new UserProfile(userEmail).setVisible(true);
        this.dispose();
                                              
      // TODO add your handling code here:
    }//GEN-LAST:event_btnProfileActionPerformed

    private void btnFindBloodBanksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFindBloodBanksActionPerformed

        showBloodBanksList();
       // TODO add your handling code here:
    }//GEN-LAST:event_btnFindBloodBanksActionPerformed

    private void btnRequestBloodActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestBloodActionPerformed
        new DonorForm(userEmail).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnRequestBloodActionPerformed

    private void btnRequestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestActionPerformed
        new RecipientForm(userEmail).setVisible(true);
        this.dispose();        this.dispose();    }//GEN-LAST:event_btnRequestActionPerformed
    
   private void showBloodBanksList() {
        try {
            Connection conn = new config().connectDB();
            // Ensure table exists so we don't crash if no banks added yet
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS blood_banks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
                "address TEXT, contact_number TEXT, email TEXT, operating_hours TEXT, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

            PreparedStatement ps = conn.prepareStatement(
                "SELECT name, address, contact_number, email, operating_hours " +
                "FROM blood_banks ORDER BY name ASC");
            ResultSet rs = ps.executeQuery();

            String[] cols = {"Name", "Address", "Contact", "Email", "Hours"};
            javax.swing.table.DefaultTableModel model =
                new javax.swing.table.DefaultTableModel(cols, 0) {
                    public boolean isCellEditable(int r, int c) { return false; }
                };

            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("contact_number"),
                    rs.getString("email"),
                    rs.getString("operating_hours")
                });
                count++;
            }
            rs.close(); ps.close(); conn.close();

            if (count == 0) {
                JOptionPane.showMessageDialog(this,
                    "No blood banks have been added yet.\nPlease check back later.",
                    "Blood Banks", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JTable bankTable = new JTable(model);
            bankTable.setFillsViewportHeight(true);
            JScrollPane scroll = new JScrollPane(bankTable);
            scroll.setPreferredSize(new java.awt.Dimension(650, 200));

            JOptionPane.showMessageDialog(this, scroll,
                "Available Blood Banks (" + count + " found)",
                JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading blood banks: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadUserInfo() {
        try {
            Connection conn = new config().connectDB();
            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT name FROM users WHERE email = ?");
            pstmt.setString(1, userEmail);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                userName = rs.getString("name");
                lblWelcome.setText("Welcome, " + userName + "!");
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading user info: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(UserDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new UserDashboard("user@email.com").setVisible(true));
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnFindBloodBanks;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnProfile;
    private javax.swing.JButton btnRequest;
    private javax.swing.JButton btnRequestBlood;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel lblWelcome1;
    // End of variables declaration//GEN-END:variables
}
