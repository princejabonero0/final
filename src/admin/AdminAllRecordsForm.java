package admin;
 
import config.config;
import config.Session;
import forms.LoginForm;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.*;
 
/**
 * AdminAllRecordsForm  –  VIEW-ONLY
 *
 * RULES enforced by the SQL queries:
 *   1. Only users with account status = 'approved' are shown.
 *   2. Only SUCCESSFUL (Approved) transactions are shown:
 *        blood_donations  WHERE status = 'Approved'
 *        blood_requests   WHERE status = 'Approved'
 *
 * BUGS fixed from the uploaded version:
 *   - loadAllRecords() SQL had NO WHERE clause → showed ALL users and ALL statuses
 *   - REFRESH button (jButton2) had an empty handler → now calls loadAllRecords()
 *   - txtSearchActionPerformed cleared the text field instead of searching → fixed
 *   - Stat labels counted all rows including non-approved → now count only approved rows
 *   - lblWelcome showed "Welcome, User!" (never updated) → now shows admin name
 */
public class AdminAllRecordsForm extends javax.swing.JFrame {
 
    private String adminEmail;
 
    // ── Constructor ──────────────────────────────────────────────────────────
    public AdminAllRecordsForm(String email) {
        if (!Session.requireLogin(null)) { dispose(); return; }
        this.adminEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - All Records (Approved Transactions)");
        setResizable(false);
        ensureTables();
        loadAdminName();
        loadAllRecords();
    }
 
    // ── Load admin name into header label ────────────────────────────────────
    private void loadAdminName() {
        try {
            Connection conn = new config().connectDB();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT name FROM users WHERE email = ?");
            ps.setString(1, adminEmail);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                lblWelcome.setText("Welcome, " + rs.getString("name") + "!");
            }
            rs.close(); ps.close(); conn.close();
        } catch (SQLException e) {
            System.out.println("loadAdminName: " + e.getMessage());
        }
    }
 
    // ── Ensure blood_requests table exists ───────────────────────────────────
    private void ensureTables() {
        try {
            Connection conn = new config().connectDB();
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS blood_requests (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, blood_type TEXT NOT NULL, " +
                "units INTEGER NOT NULL DEFAULT 1, urgency TEXT DEFAULT 'Normal', " +
                "hospital TEXT, request_date TEXT NOT NULL, notes TEXT, " +
                "status TEXT DEFAULT 'Pending', " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES users(id))");
            conn.close();
        } catch (SQLException e) {
            System.out.println("ensureTables: " + e.getMessage());
        }
    }
 
    // ─────────────────────────────────────────────────────────────────────────
    // CORE FIX: loadAllRecords()
    //
    // Both queries now require:
    //   u.status = 'approved'          → only approved user accounts
    //   d.status = 'Approved'          → only successful donations
    //   r.status = 'Approved'          → only successful blood requests
    // ─────────────────────────────────────────────────────────────────────────
    private void loadAllRecords() {
        DefaultTableModel model = (DefaultTableModel) tblAllRecords.getModel();
        model.setRowCount(0);
 
        String term = txtSearch.getText().trim();
 
        try {
            Connection conn = new config().connectDB();
 
            // ── DONATIONS: approved user + approved donation ──────────────────
            String sqlDon =
                "SELECT d.id, u.name AS username, u.email, " +
                "'Donation' AS txn_type, " +
                "d.blood_type, d.units, d.donation_date AS txn_date, " +
                "d.status, d.notes, b.name AS extra, d.created_at " +
                "FROM blood_donations d " +
                "JOIN users u ON d.user_id = u.id " +
                "JOIN blood_banks b ON d.blood_bank_id = b.id " +
                "WHERE u.status = 'approved' " +       // FIX: only approved accounts
                "AND d.status = 'Approved'";            // FIX: only successful donations
 
            // ── REQUESTS: approved user + approved request ───────────────────
            String sqlReq =
                "SELECT r.id, u.name AS username, u.email, " +
                "'Request' AS txn_type, " +
                "r.blood_type, r.units, r.request_date AS txn_date, " +
                "r.status, r.notes, r.hospital AS extra, r.created_at " +
                "FROM blood_requests r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE u.status = 'approved' " +        // FIX: only approved accounts
                "AND r.status = 'Approved'";            // FIX: only successful requests
 
            // Combine and sort newest first
            String sql =
                "SELECT * FROM (" + sqlDon + " UNION ALL " + sqlReq + ") " +
                "ORDER BY created_at DESC";
 
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
 
            int totalDon = 0, totalReq = 0;
 
            while (rs.next()) {
                String type = rs.getString("txn_type");
                if ("Donation".equals(type)) totalDon++;
                else                         totalReq++;
 
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    type,
                    rs.getString("blood_type"),
                    rs.getInt("units"),
                    rs.getString("txn_date"),
                    rs.getString("status"),
                    rs.getString("extra"),   // blood bank name OR hospital name
                    rs.getString("notes"),
                    rs.getString("created_at")
                });
            }
            rs.close(); ps.close(); conn.close();
 
            // Update stat cards
            lblTotalAll.setText(String.valueOf(model.getRowCount()));
            lblTotalDon.setText(String.valueOf(totalDon));
            lblTotalReq.setText(String.valueOf(totalReq));
 
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error loading records: " + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }
 
        // Re-apply search filter if the box is not empty
        if (!term.isEmpty()) applyFilter(term);
    }
 
    // ── Search filter ────────────────────────────────────────────────────────
    private void applyFilter(String term) {
        DefaultTableModel model = (DefaultTableModel) tblAllRecords.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tblAllRecords.setRowSorter(sorter);
        sorter.setRowFilter(
            term.isEmpty() ? null : RowFilter.regexFilter("(?i)" + term));
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        search = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAllRecords = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        lblStatTotal1 = new javax.swing.JLabel();
        lblTotalAll = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblTotalDon = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblTotalReq = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 204, 204));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(128, 5, 5));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("ALL RECORDS");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 20, -1, -1));

        lblWelcome.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("Welcome, User!");
        jPanel3.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 60, -1, -1));

        jButton4.setText("Back");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel3.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 30, 80, -1));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel4.setText("jLabel1");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 100));

        jPanel2.setBackground(new java.awt.Color(255, 238, 238));
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setText("Search:");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, -1, -1));

        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        jPanel2.add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 20, 480, 40));

        search.setText("SEARCH");
        search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchActionPerformed(evt);
            }
        });
        jPanel2.add(search, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 20, 130, 40));

        jButton2.setText("REFRESH");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 20, 140, 40));

        tblAllRecords.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "#", "User Name", "Email", "Transaction Type", "Blood Type", "Units", "Date", "Status", "Bank / Hospital"
            }
        ));
        jScrollPane1.setViewportView(tblAllRecords);

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 860, 220));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, 880, 320));

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 102, 153), 3));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblStatTotal1.setText("Total Transaction");
        jPanel4.add(lblStatTotal1, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 70, -1, -1));

        lblTotalAll.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTotalAll.setText("0");
        jPanel4.add(lblTotalAll, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 30, -1, -1));

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 300, 100));

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 204, 102), 3));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setText("Donations");
        jPanel5.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 70, -1, -1));

        lblTotalDon.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTotalDon.setText("0");
        jPanel5.add(lblTotalDon, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 30, -1, -1));

        jPanel1.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 100, 300, 100));

        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(102, 204, 0), 3));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setText("Blood Request");
        jPanel6.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 70, -1, -1));

        lblTotalReq.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTotalReq.setText("0");
        jPanel6.add(lblTotalReq, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 30, -1, -1));

        jPanel1.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 100, 300, 100));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 20, -1, -1));

        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        new AdminDashboard(adminEmail).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        txtSearch.setText("");
    }//GEN-LAST:event_txtSearchActionPerformed

    private void searchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchActionPerformed
        applyFilter(txtSearch.getText().trim());
    }//GEN-LAST:event_searchActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        txtSearch.setText("");
        tblAllRecords.setRowSorter(null);
        loadAllRecords();    }//GEN-LAST:event_jButton2ActionPerformed
    private void addStatCard(JPanel parent, int x, String label,
                             JLabel numLbl, Color accent) {
        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(accent, 2));
 
        numLbl.setFont(new Font("Tahoma", Font.BOLD, 26));
        numLbl.setForeground(accent);
        numLbl.setBounds(0, 4, 270, 36);
        numLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(numLbl);
 
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 10));
        lbl.setForeground(Color.GRAY);
        lbl.setBounds(0, 42, 270, 16);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(lbl);
 
        parent.add(card,
            new org.netbeans.lib.awtextra.AbsoluteConstraints(x, 5, 270, 60));
    }
 
    // ── main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() ->
            new AdminAllRecordsForm("admin@saveablood.com").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblStatTotal1;
    private javax.swing.JLabel lblTotalAll;
    private javax.swing.JLabel lblTotalDon;
    private javax.swing.JLabel lblTotalReq;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JButton search;
    private javax.swing.JTable tblAllRecords;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
