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
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.*;
/**
 *
 * @author HP Pro C640
 */
public class Bloodbank_Form extends javax.swing.JFrame {
    private String adminEmail;
    private int selectedBankId = -1;

    public Bloodbank_Form(String email) {
        if (!Session.requireLogin(null)) { dispose(); return; }
        this.adminEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - Blood Banks Masterlist");
        setResizable(false);
        ensureTableExists();
        loadBloodBanks();

        // ── Row-click listener: populate form for editing ─────────────────
        tblBanks.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateFormFromSelectedRow();
        });
    }

    private void ensureTableExists() {
        try {
            Connection conn = new config().connectDB();
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS blood_banks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
                "address TEXT, contact_number TEXT, email TEXT, operating_hours TEXT, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");
            conn.close();
        } catch (SQLException e) {
            System.out.println("Table check: " + e.getMessage());
        }
    }

    private void loadBloodBanks() {
        DefaultTableModel model = (DefaultTableModel) tblBanks.getModel();
        model.setRowCount(0);
        try {
            Connection conn = new config().connectDB();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, name, address, contact_number, email, operating_hours " +
                "FROM blood_banks ORDER BY id DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("contact_number"),
                    rs.getString("email"),
                    rs.getString("operating_hours")
                });
            }
            rs.close(); ps.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Load error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateFormFromSelectedRow() {
        int row = tblBanks.getSelectedRow();
        if (row < 0) return;
        int modelRow = tblBanks.convertRowIndexToModel(row);
        selectedBankId = (int) tblBanks.getModel().getValueAt(modelRow, 0);
        txtName.setText(safe(tblBanks.getModel().getValueAt(modelRow, 1)));
        txtAddress.setText(safe(tblBanks.getModel().getValueAt(modelRow, 2)));
        txtContact.setText(safe(tblBanks.getModel().getValueAt(modelRow, 3)));
        txtBankEmail.setText(safe(tblBanks.getModel().getValueAt(modelRow, 4)));
        txtHours.setText(safe(tblBanks.getModel().getValueAt(modelRow, 5)));
        lblFormMode.setText("✏  Edit Mode — ID: " + selectedBankId);
        lblFormMode.setForeground(new Color(0, 102, 204));
        btnSave.setText("UPDATE");
    }

    private void clearForm() {
        selectedBankId = -1;
        txtName.setText(""); txtAddress.setText("");
        txtContact.setText(""); txtBankEmail.setText(""); txtHours.setText("");
        tblBanks.clearSelection();
        lblFormMode.setText("➕  Add New Blood Bank");
        lblFormMode.setForeground(new Color(0, 128, 0));
        btnSave.setText("SAVE");
        txtName.requestFocus();
    }

    private String safe(Object o) { return o == null ? "" : o.toString(); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        btnClear = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblBanks = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        btnNew = new javax.swing.JButton();
        btnDeleteBank = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();
        txtContact = new javax.swing.JTextField();
        txtBankEmail = new javax.swing.JTextField();
        txtName = new javax.swing.JTextField();
        txtAddress = new javax.swing.JTextField();
        txtHours = new javax.swing.JTextField();
        lblFormMode = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(128, 5, 5));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(240, 240, 240));
        jLabel1.setText("Blood Banks Masterlist");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 20, -1, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(240, 240, 240));
        jLabel3.setText("Admin - Manage Blood Bank Records");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 70, -1, -1));

        btnLogout.setText("Logout");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        jPanel2.add(btnLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 40, -1, -1));

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        jPanel2.add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(685, 40, 90, -1));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel5.setText("jLabel1");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 100));

        jPanel3.setBackground(new java.awt.Color(255, 204, 204));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(204, 0, 0));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Admin Dashboard");
        jPanel4.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        lblWelcome.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("Welcome, Admin");
        jPanel4.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, -1, -1));

        jPanel3.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 700, 100));

        jPanel5.setBackground(new java.awt.Color(255, 238, 238));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnClear.setText("CLEAR");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        jPanel5.add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 20, 130, 30));

        jLabel4.setText("Search :");
        jPanel5.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtSearchKeyPressed(evt);
            }
        });
        jPanel5.add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 20, 510, 30));

        btnSearch.setText("SEARCH");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        jPanel5.add(btnSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 20, 120, 30));

        tblBanks.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "NAME", "Address", "Contact", "Email", "Hours"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Object.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblBanks);

        jPanel5.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, 840, 100));

        jPanel6.setBackground(new java.awt.Color(255, 204, 204));
        jPanel6.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.LOWERED));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnNew.setBackground(new java.awt.Color(51, 102, 255));
        btnNew.setText("NEW");
        btnNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNewActionPerformed(evt);
            }
        });
        jPanel6.add(btnNew, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 120, 240, -1));

        btnDeleteBank.setBackground(new java.awt.Color(255, 51, 51));
        btnDeleteBank.setText("DELETE");
        btnDeleteBank.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteBankActionPerformed(evt);
            }
        });
        jPanel6.add(btnDeleteBank, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 200, 240, 30));

        btnSave.setBackground(new java.awt.Color(0, 204, 0));
        btnSave.setText("UPDATE");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });
        jPanel6.add(btnSave, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 160, 240, 30));
        jPanel6.add(txtContact, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 70, 240, 30));

        txtBankEmail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBankEmailActionPerformed(evt);
            }
        });
        jPanel6.add(txtBankEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 140, 240, 30));
        jPanel6.add(txtName, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, 240, 30));
        jPanel6.add(txtAddress, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 70, 230, 30));
        jPanel6.add(txtHours, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 140, 230, 30));

        lblFormMode.setText("✏  Edit Mode — ID:");
        jPanel6.add(lblFormMode, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel6.setText("Bank Name:");
        jPanel6.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 40, -1, -1));

        jLabel7.setText("Email:");
        jPanel6.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, -1, -1));

        jLabel8.setText("Address:");
        jPanel6.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 40, -1, -1));

        jLabel9.setText("Operating Hours:");
        jPanel6.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 110, -1, -1));

        jLabel10.setText("Contact No.:");
        jPanel6.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 40, -1, -1));

        jPanel5.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 170, 840, 240));

        jPanel3.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 880, 420));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 20, -1, -1));

        jPanel3.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 610));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Session.logout();
            new LoginForm().setVisible(true);
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        new AdminDashboard(adminEmail).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed

    }//GEN-LAST:event_txtSearchActionPerformed

    private void txtSearchKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchKeyPressed

    }//GEN-LAST:event_txtSearchKeyPressed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        String term = txtSearch.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tblBanks.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tblBanks.setRowSorter(sorter);
        sorter.setRowFilter(term.isEmpty() ? null : RowFilter.regexFilter("(?i)" + term));
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewActionPerformed
        clearForm();
    }//GEN-LAST:event_btnNewActionPerformed

    private void btnDeleteBankActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteBankActionPerformed
        if (selectedBankId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a blood bank to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete bank: \"" + txtName.getText() + "\"?\nThis cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = new config().connectDB();
                PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM blood_banks WHERE id=?");
                ps.setInt(1, selectedBankId);
                ps.executeUpdate(); ps.close(); conn.close();
                JOptionPane.showMessageDialog(this, "Deleted successfully.");
                clearForm(); loadBloodBanks();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnDeleteBankActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed

        // ── Collect field values ──────────────────────────────────────────
        String name    = txtName.getText().trim();
        String address = txtAddress.getText().trim();
        String contact = txtContact.getText().trim();
        String email   = txtBankEmail.getText().trim();
        String hours   = txtHours.getText().trim();

        // ── Validation: All fields required ──────────────────────────────
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Bank Name is required!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtName.requestFocus();
            return;
        }

        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Address is required!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtAddress.requestFocus();
            return;
        }

        if (contact.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Contact Number is required!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtContact.requestFocus();
            return;
        }

        if (!contact.matches("^[0-9]{7,15}$")) {
            JOptionPane.showMessageDialog(this,
                "Contact Number must contain digits only (7-15 digits)!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtContact.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Email is required!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtBankEmail.requestFocus();
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid email address (must contain @)!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtBankEmail.requestFocus();
            return;
        }

        if (hours.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Operating Hours is required!",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtHours.requestFocus();
            return;
        }

        // ── All validations passed — save to DB ───────────────────────────
        try {
            Connection conn = new config().connectDB();
            PreparedStatement ps;
            if (selectedBankId == -1) {
                ps = conn.prepareStatement(
                    "INSERT INTO blood_banks (name, address, contact_number, email, operating_hours) " +
                    "VALUES (?, ?, ?, ?, ?)");
                ps.setString(1, name);
                ps.setString(2, address);
                ps.setString(3, contact);
                ps.setString(4, email);
                ps.setString(5, hours);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Blood bank added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                ps = conn.prepareStatement(
                    "UPDATE blood_banks SET name=?, address=?, contact_number=?, email=?, " +
                    "operating_hours=? WHERE id=?");
                ps.setString(1, name);
                ps.setString(2, address);
                ps.setString(3, contact);
                ps.setString(4, email);
                ps.setString(5, hours);
                ps.setInt(6, selectedBankId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Blood bank updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
            ps.close(); conn.close();
            clearForm(); loadBloodBanks();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSaveActionPerformed

    private void txtBankEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBankEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBankEmailActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new BloodBankForm("admin@saveablood.com").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDeleteBank;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNew;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnSearch;
    private javax.swing.JLabel jLabel1;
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
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblFormMode;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JTable tblBanks;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtBankEmail;
    private javax.swing.JTextField txtContact;
    private javax.swing.JTextField txtHours;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
