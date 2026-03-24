package admin;
 
import config.config;
import config.Session;
import forms.LoginForm;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.sql.*;
 
/**
 * AdminBloodRequestsForm – Admin view of ALL blood requests submitted by users.
 * Admin can Approve or Reject each request.
 * Package: admin
 *
 * Depends on the blood_requests table (created by RecipientForm if not yet present).
 */
public class AdminBloodRequestsForm extends javax.swing.JFrame {
 
    private String adminEmail;
 
    public AdminBloodRequestsForm(String email) {
        if (!Session.requireLogin(null)) { dispose(); return; }
        this.adminEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - Blood Requests (Admin)");
        setResizable(false);
        ensureTable();
        loadStats();
        loadRequests();
    }
 
    // ── Ensure table exists ───────────────────────────────────────────────────
    private void ensureTable() {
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
            System.out.println("Table ensure: " + e.getMessage());
        }
    }
 
    // ── Load stat counts ─────────────────────────────────────────────────────
    private void loadStats() {
        try {
            Connection conn = new config().connectDB();
            ResultSet rs;
 
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) AS n FROM blood_requests");
            if (rs.next()) lblTotal.setText(String.valueOf(rs.getInt("n")));
            rs.close();
 
            PreparedStatement ps;
            ps = conn.prepareStatement("SELECT COUNT(*) AS n FROM blood_requests WHERE status=?");
            ps.setString(1, "Pending");
            rs = ps.executeQuery();
            if (rs.next()) lblPending.setText(String.valueOf(rs.getInt("n")));
            rs.close(); ps.close();
 
            ps = conn.prepareStatement("SELECT COUNT(*) AS n FROM blood_requests WHERE status=?");
            ps.setString(1, "Approved");
            rs = ps.executeQuery();
            if (rs.next()) lblApproved.setText(String.valueOf(rs.getInt("n")));
            rs.close(); ps.close();
 
            ps = conn.prepareStatement("SELECT COUNT(*) AS n FROM blood_requests WHERE status=?");
            ps.setString(1, "Rejected");
            rs = ps.executeQuery();
            if (rs.next()) lblRejected.setText(String.valueOf(rs.getInt("n")));
            rs.close(); ps.close();
 
            conn.close();
        } catch (SQLException e) {
            System.out.println("Stats error: " + e.getMessage());
        }
    }
 
    // ── Load all blood requests ───────────────────────────────────────────────
    private void loadRequests() {
        DefaultTableModel model = (DefaultTableModel) tblRequests.getModel();
        model.setRowCount(0);
        String search = txtSearch.getText().trim();
        try {
            Connection conn = new config().connectDB();
            String sql =
                "SELECT r.id, u.name AS requester, u.email, r.blood_type, r.units, " +
                "r.urgency, r.hospital, r.request_date, r.status, r.notes, r.created_at " +
                "FROM blood_requests r " +
                "JOIN users u ON r.user_id = u.id";
            if (!search.isEmpty()) {
                sql += " WHERE (u.name LIKE ? OR r.blood_type LIKE ? OR r.status LIKE ? OR r.hospital LIKE ?)";
            }
            sql += " ORDER BY r.id DESC";
 
            PreparedStatement ps = conn.prepareStatement(sql);
            if (!search.isEmpty()) {
                String w = "%" + search + "%";
                ps.setString(1, w); ps.setString(2, w);
                ps.setString(3, w); ps.setString(4, w);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("requester"),
                    rs.getString("email"),
                    rs.getString("blood_type"),
                    rs.getInt("units"),
                    rs.getString("urgency"),
                    rs.getString("hospital"),
                    rs.getString("request_date"),
                    rs.getString("status"),
                    rs.getString("notes"),
                    rs.getString("created_at")
                });
            }
            rs.close(); ps.close(); conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }
 
    // ── Update request status ─────────────────────────────────────────────────
    private void updateStatus(String newStatus) {
        int row = tblRequests.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a request first.");
            return;
        }
        int modelRow = tblRequests.convertRowIndexToModel(row);
        int    id        = (int) tblRequests.getModel().getValueAt(modelRow, 0);
        String requester = tblRequests.getModel().getValueAt(modelRow, 1).toString();
        String bloodType = tblRequests.getModel().getValueAt(modelRow, 3).toString();
 
        int confirm = JOptionPane.showConfirmDialog(this,
            "Set request #" + id + " (" + requester + " needs " + bloodType + ") to \"" + newStatus + "\"?",
            "Confirm Status Update", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = new config().connectDB();
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE blood_requests SET status=? WHERE id=?");
                ps.setString(1, newStatus); ps.setInt(2, id);
                ps.executeUpdate(); ps.close(); conn.close();
                JOptionPane.showMessageDialog(this,
                    "Request #" + id + " set to \"" + newStatus + "\" successfully.");
                loadStats(); loadRequests();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        search = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        btnRefresh1 = new javax.swing.JButton();
        cancelRequest = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        lblStatTotal1 = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblPending = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblApproved = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblRejected = new javax.swing.JLabel();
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
        jLabel5.setText("REQUEST RECORDS");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 20, -1, -1));

        lblWelcome.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("Welcome, User!");
        jPanel3.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 60, -1, -1));

        jButton4.setBackground(new java.awt.Color(255, 204, 204));
        jButton4.setText("Back");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel3.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 30, 80, -1));

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/logsss.jpg"))); // NOI18N
        jLabel7.setText("jLabel1");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 80));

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

        btnRefresh1.setBackground(new java.awt.Color(51, 204, 0));
        btnRefresh1.setText("APPROVED");
        btnRefresh1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefresh1ActionPerformed(evt);
            }
        });
        jPanel2.add(btnRefresh1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 260, 130, 40));

        cancelRequest.setBackground(new java.awt.Color(204, 0, 51));
        cancelRequest.setText("REJECT");
        cancelRequest.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelRequestActionPerformed(evt);
            }
        });
        jPanel2.add(cancelRequest, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 260, 150, 40));

        tblRequests.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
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
                "ID", "Requester", "Email", "Blood", "Units", "Urgency", "Hospital", "Date", "Status"
            }
        ));
        jScrollPane1.setViewportView(tblRequests);

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 860, 150));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, 880, 320));

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 102, 102), 3));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblStatTotal1.setText("Total");
        jPanel4.add(lblStatTotal1, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 70, -1, -1));

        lblTotal.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTotal.setText("0");
        jPanel4.add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 30, -1, -1));

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 220, 100));

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 204, 102), 3));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setText("Pending");
        jPanel5.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 70, -1, -1));

        lblPending.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblPending.setText("0");
        jPanel5.add(lblPending, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 30, -1, -1));

        jPanel1.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 100, 230, 100));

        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(102, 204, 0), 3));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setText("Approved");
        jPanel6.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 70, -1, -1));

        lblApproved.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblApproved.setText("0");
        jPanel6.add(lblApproved, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 30, -1, -1));

        jPanel1.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 100, 220, 100));

        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 51, 51), 3));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setText("Rejected");
        jPanel7.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 70, -1, -1));

        lblRejected.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblRejected.setText("0");
        jPanel7.add(lblRejected, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 30, -1, -1));

        jPanel1.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 100, 230, 100));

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
        String term = txtSearch.getText().trim();

        DefaultTableModel model = (DefaultTableModel) tblRequests.getModel();

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

        tblRequests.setRowSorter(sorter);

        sorter.setRowFilter(term.isEmpty() ? null : RowFilter.regexFilter("(?i)" + term));
    }//GEN-LAST:event_searchActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void cancelRequestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelRequestActionPerformed
        updateStatus("Rejected");
    }//GEN-LAST:event_cancelRequestActionPerformed

    private void btnRefresh1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefresh1ActionPerformed
        updateStatus("Approved");
    }//GEN-LAST:event_btnRefresh1ActionPerformed

    private void setupStatPanel(javax.swing.JPanel p, String label, javax.swing.JLabel numLbl, java.awt.Color accent) {
        p.setBackground(java.awt.Color.WHITE);
        p.setBorder(javax.swing.BorderFactory.createLineBorder(accent, 2));
        p.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
 
        numLbl.setFont(new java.awt.Font("Tahoma", 1, 26));
        numLbl.setForeground(accent);
        p.add(numLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 10, -1, -1));
 
        javax.swing.JLabel lbl = new javax.swing.JLabel(label);
        lbl.setFont(new java.awt.Font("Tahoma", 0, 11));
        lbl.setForeground(java.awt.Color.GRAY);
        p.add(lbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 50, -1, -1));
    }
 
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() ->
            new AdminBloodRequestsForm("admin@saveablood.com").setVisible(true));
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRefresh1;
    private javax.swing.JButton cancelRequest;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblApproved;
    private javax.swing.JLabel lblPending;
    private javax.swing.JLabel lblRejected;
    private javax.swing.JLabel lblStatTotal1;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JButton search;
    private javax.swing.JTable tblRequests;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
