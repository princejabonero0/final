package admin;
 
import forms.LoginForm;
import config.config;
import config.Session;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import javax.swing.table.TableRowSorter;
 
public class AdminDashboard extends javax.swing.JFrame {
 
    private String adminEmail;
    private int    adminId;
 
    public AdminDashboard(String email) {
        if (!Session.requireLogin(null)) { dispose(); return; }
        if (!Session.getInstance().isAdmin()) {
            JOptionPane.showMessageDialog(null, "Access denied. Admins only.",
                "Unauthorized", JOptionPane.ERROR_MESSAGE);
            new LoginForm().setVisible(true);
            dispose();
            return;
        }
        this.adminEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - Admin Dashboard");
        loadAdminInfo();
        loadUsersData();
    }
 
    private void loadAdminInfo() {
        try {
            Connection conn = new config().connectDB();
            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT id, name FROM users WHERE email = ?");
            pstmt.setString(1, adminEmail);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                adminId = rs.getInt("id");
                lblWelcome.setText("Welcome, " + rs.getString("name"));
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading admin info: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
 
    private void loadUsersData() {
        DefaultTableModel model = (DefaultTableModel) tblUsers.getModel();
        model.setRowCount(0);
        try {
            Connection conn = new config().connectDB();
            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT id, name, email, type, status, created_at FROM users " +
                "WHERE type = 'user' ORDER BY id DESC");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("type"),
                    rs.getString("status") != null ? rs.getString("status") : "pending",
                    rs.getString("created_at")
                });
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
 
    public void searchTable() {
        DefaultTableModel model = (DefaultTableModel) tblUsers.getModel();
        TableRowSorter<DefaultTableModel> tr = new TableRowSorter<>(model);
        tblUsers.setRowSorter(tr);
        tr.setRowFilter(RowFilter.regexFilter("(?i)" + txtSearch.getText().trim()));
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblUsers = new javax.swing.JTable();
        btnViewProfile = new javax.swing.JButton();
        btnEditUser = new javax.swing.JButton();
        btnDeleteUser = new javax.swing.JButton();
        btnAddUser = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        btnProfile = new javax.swing.JButton();
        btnBloodBank = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        REQUEST = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        btnApprove = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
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
        jLabel2.setText("Admin Dashboard");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 10, -1, -1));

        lblWelcome.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("Welcome, Admin");
        jPanel2.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 50, -1, -1));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel3.setText("jLabel1");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 100));

        jPanel3.setBackground(new java.awt.Color(255, 238, 238));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel1.setText("All Registered User");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 10, -1, -1));

        btnRefresh.setText("REFRESH");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        jPanel3.add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(729, 60, 130, -1));

        jLabel4.setText("Search by name or email:");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 60, -1, -1));

        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtSearchKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtSearchKeyTyped(evt);
            }
        });
        jPanel3.add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 60, 210, -1));

        btnSearch.setText("SEARCH");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        jPanel3.add(btnSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 60, 130, -1));

        tblUsers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "NAME", "EMAIL", "TYPE", "STATUS"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblUsers);
        if (tblUsers.getColumnModel().getColumnCount() > 0) {
            tblUsers.getColumnModel().getColumn(0).setPreferredWidth(3);
        }

        jPanel3.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 100, 680, 210));

        btnViewProfile.setBackground(new java.awt.Color(0, 102, 204));
        btnViewProfile.setText("VIEW SELECTED USER");
        btnViewProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewProfileActionPerformed(evt);
            }
        });
        jPanel3.add(btnViewProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 370, 330, 40));

        btnEditUser.setBackground(new java.awt.Color(0, 102, 204));
        btnEditUser.setText("EDIT");
        btnEditUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditUserActionPerformed(evt);
            }
        });
        jPanel3.add(btnEditUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 320, 200, 40));

        btnDeleteUser.setBackground(new java.awt.Color(255, 51, 51));
        btnDeleteUser.setText("DELETE");
        btnDeleteUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteUserActionPerformed(evt);
            }
        });
        jPanel3.add(btnDeleteUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 320, 210, 40));

        btnAddUser.setBackground(new java.awt.Color(0, 102, 204));
        btnAddUser.setText("ADD USER");
        btnAddUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddUserActionPerformed(evt);
            }
        });
        jPanel3.add(btnAddUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 320, 230, 40));

        jPanel4.setBackground(new java.awt.Color(128, 5, 5));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnProfile.setBackground(new java.awt.Color(255, 204, 204));
        btnProfile.setText("MY PROFILE");
        btnProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProfileActionPerformed(evt);
            }
        });
        jPanel4.add(btnProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, 150, 40));

        btnBloodBank.setBackground(new java.awt.Color(255, 204, 204));
        btnBloodBank.setText("BLOOD BANK");
        btnBloodBank.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBloodBankActionPerformed(evt);
            }
        });
        jPanel4.add(btnBloodBank, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, 150, 40));

        jButton1.setBackground(new java.awt.Color(255, 204, 204));
        jButton1.setText("DONATIONS");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, 150, 40));

        jButton2.setBackground(new java.awt.Color(255, 204, 204));
        jButton2.setText("CERTIFICATES");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 230, 150, 40));

        REQUEST.setBackground(new java.awt.Color(255, 204, 204));
        REQUEST.setText("REQUEST");
        REQUEST.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                REQUESTActionPerformed(evt);
            }
        });
        jPanel4.add(REQUEST, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 180, 150, 40));

        jButton3.setBackground(new java.awt.Color(255, 204, 204));
        jButton3.setText("ALL TRANSACTION");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 280, 150, 40));

        btnLogout.setBackground(new java.awt.Color(255, 0, 51));
        btnLogout.setText("LOGOUT");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        jPanel4.add(btnLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 390, 150, -1));

        jPanel3.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -10, 170, 490));

        btnApprove.setBackground(new java.awt.Color(51, 153, 0));
        btnApprove.setText("APPROVE USER");
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });
        jPanel3.add(btnApprove, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 370, 330, 40));
        jPanel3.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 40, 680, 10));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 880, 420));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 20, -1, -1));

        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

   
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        searchTable();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Session.logout();
            new LoginForm().setVisible(true);
            this.dispose();}
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtSearch.setText("");
        tblUsers.setRowSorter(null);
        loadUsersData();       
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnViewProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewProfileActionPerformed
        int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to view their profile!",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Convert view row to model row (in case sorted/filtered)
        int modelRow = tblUsers.convertRowIndexToModel(row);
        String userEmail = tblUsers.getModel().getValueAt(modelRow, 2).toString();
        String userName  = tblUsers.getModel().getValueAt(modelRow, 1).toString();
        showUserProfileDialog(userEmail, userName);
    }//GEN-LAST:event_btnViewProfileActionPerformed

    private void btnProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProfileActionPerformed
        AdminProfile ap = new AdminProfile(adminEmail);
        ap.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnProfileActionPerformed

    private void btnEditUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditUserActionPerformed
        int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to edit!",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblUsers.convertRowIndexToModel(row);
        int    userId       = (int)    tblUsers.getModel().getValueAt(modelRow, 0);
        String currentName  = tblUsers.getModel().getValueAt(modelRow, 1).toString();
        String currentEmail = tblUsers.getModel().getValueAt(modelRow, 2).toString();

        JTextField nameField  = new JTextField(currentName);
        JTextField emailField = new JTextField(currentEmail);

        int result = JOptionPane.showConfirmDialog(this,
            new Object[]{"Full Name:", nameField, "Email:", emailField},
            "Edit User", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String newName  = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            if (newName.isEmpty() || newEmail.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be empty!",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                Connection conn = new config().connectDB();
                PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE users SET name = ?, email = ? WHERE id = ?");
                pstmt.setString(1, newName);
                pstmt.setString(2, newEmail);
                pstmt.setInt(3, userId);
                pstmt.executeUpdate();
                pstmt.close(); conn.close();
                JOptionPane.showMessageDialog(this, "User updated successfully!");
                loadUsersData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        
        }    }//GEN-LAST:event_btnEditUserActionPerformed

    private void btnDeleteUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteUserActionPerformed
         int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete!",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow  = tblUsers.convertRowIndexToModel(row);
        int    userId   = (int)    tblUsers.getModel().getValueAt(modelRow, 0);
        String userName = tblUsers.getModel().getValueAt(modelRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete user: " + userName + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = new config().connectDB();
                // Delete profile data first (ignore if table doesn't exist)
                try {
                    PreparedStatement p1 = conn.prepareStatement(
                        "DELETE FROM profiles WHERE user_id = ?");
                    p1.setInt(1, userId); p1.executeUpdate(); p1.close();
                } catch (SQLException ignored) {}

                PreparedStatement p2 = conn.prepareStatement(
                    "DELETE FROM users WHERE id = ?");
                p2.setInt(1, userId); p2.executeUpdate(); p2.close();
                conn.close();
                JOptionPane.showMessageDialog(this, "User deleted successfully!");
                loadUsersData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnDeleteUserActionPerformed

    private void btnAddUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddUserActionPerformed
        JTextField nameField  = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passField = new JPasswordField();

        int result = JOptionPane.showConfirmDialog(this,
            new Object[]{"Full Name:", nameField, "Email:", emailField, "Password:", passField},
            "Add New User", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String name     = nameField.getText().trim();
            String email    = emailField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Strict email validation: must have @ and a domain with a dot (e.g. .com)
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address (e.g. name@example.com)!",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long!",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                Connection conn = new config().connectDB();
                // Insert with status = 'pending' — admin must approve before the user can log in
                PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO users (name, email, password, type, status) VALUES (?, ?, ?, 'user', 'pending')");
                pstmt.setString(1, name);
                pstmt.setString(2, email);
                pstmt.setString(3, password);
                pstmt.executeUpdate();
                pstmt.close(); conn.close();
                JOptionPane.showMessageDialog(this,
                    "User added successfully!\nStatus is set to PENDING — use the Approve button to activate the account.",
                    "User Added", JOptionPane.INFORMATION_MESSAGE);
                loadUsersData();
            } catch (SQLException e) {
                if (e.getMessage().contains("UNIQUE")) {
                    JOptionPane.showMessageDialog(this, "Email already exists!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        
    }    }//GEN-LAST:event_btnAddUserActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        searchTable();

    }//GEN-LAST:event_txtSearchActionPerformed

    private void txtSearchKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchKeyPressed
        searchTable();
    }//GEN-LAST:event_txtSearchKeyPressed

    private void btnBloodBankActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBloodBankActionPerformed
        new Bloodbank_Form(adminEmail).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnBloodBankActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        new DonationRecordsForm(adminEmail).setVisible(true);
                this.dispose();    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
      int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to approve!",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow  = tblUsers.convertRowIndexToModel(row);
        int    userId   = (int)    tblUsers.getModel().getValueAt(modelRow, 0);
        String userName = tblUsers.getModel().getValueAt(modelRow, 1).toString();
        String status   = tblUsers.getModel().getValueAt(modelRow, 4) != null
                          ? tblUsers.getModel().getValueAt(modelRow, 4).toString() : "pending";

        if ("approved".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, userName + " is already approved.",
                "Already Approved", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Approve account for: " + userName + "?\nThis will allow them to log in.",
            "Confirm Approval", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = new config().connectDB();
                PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE users SET status = 'approved' WHERE id = ?");
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();
                pstmt.close(); conn.close();
                JOptionPane.showMessageDialog(this, userName + "'s account has been approved. They can now log in.",
                    "Approved", JOptionPane.INFORMATION_MESSAGE);
                loadUsersData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }    }//GEN-LAST:event_btnApproveActionPerformed

    private void txtSearchKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchKeyTyped

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        new AdminCertificatesForm(adminEmail).setVisible(true);
        this.dispose();    }//GEN-LAST:event_jButton2ActionPerformed

    private void REQUESTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_REQUESTActionPerformed
        new AdminBloodRequestsForm(adminEmail).setVisible(true);
        this.dispose();    }//GEN-LAST:event_REQUESTActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        new AdminAllRecordsForm(adminEmail).setVisible(true);
        this.dispose();    }//GEN-LAST:event_jButton3ActionPerformed


    private void showUserProfileDialog(String userEmail, String userName) {
             try {
            Connection conn = new config().connectDB();
            PreparedStatement userStmt = conn.prepareStatement(
                "SELECT id FROM users WHERE email = ?");
            userStmt.setString(1, userEmail);
            ResultSet userRs = userStmt.executeQuery();
            if (!userRs.next()) {
                JOptionPane.showMessageDialog(this, "User not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int userId = userRs.getInt("id");

            PreparedStatement profileStmt = conn.prepareStatement(
                "SELECT * FROM profiles WHERE user_id = ?");
            profileStmt.setInt(1, userId);
            ResultSet profileRs = profileStmt.executeQuery();

            StringBuilder info = new StringBuilder();
            info.append("Name : ").append(userName).append("\n");
            info.append("Email: ").append(userEmail).append("\n\n");

            if (profileRs.next()) {
                info.append("Full Name   : ").append(safe(profileRs.getString("full_name"))).append("\n");
                info.append("Blood Type  : ").append(safe(profileRs.getString("blood_type"))).append("\n");
                info.append("Phone       : ").append(safe(profileRs.getString("phone"))).append("\n");
                info.append("Gender      : ").append(safe(profileRs.getString("gender"))).append("\n");
                info.append("Date of Birth: ").append(safe(profileRs.getString("date_of_birth"))).append("\n");
                info.append("Address     : ").append(safe(profileRs.getString("address"))).append("\n");
                info.append("Last Donation: ").append(safe(profileRs.getString("last_donation_date"))).append("\n");
                info.append("Active Donor : ").append(profileRs.getInt("is_active") == 1 ? "Yes" : "No").append("\n");
            } else {
                info.append("No profile information available.");
            }

            JOptionPane.showMessageDialog(this, info.toString(),
                "User Profile — View Only", JOptionPane.INFORMATION_MESSAGE);

            profileRs.close(); profileStmt.close();
            userRs.close(); userStmt.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading user profile: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private String safe(String s) { return s != null ? s : "N/A"; }
 
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new AdminDashboard("admin@saveablood.com").setVisible(true));
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton REQUEST;
    private javax.swing.JButton btnAddUser;
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnBloodBank;
    private javax.swing.JButton btnDeleteUser;
    private javax.swing.JButton btnEditUser;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnProfile;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnViewProfile;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JTable tblUsers;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
