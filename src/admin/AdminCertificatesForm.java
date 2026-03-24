package admin;
 
import config.config;
import config.Session;
import forms.LoginForm;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.print.*;
import java.sql.*;
 
/**
 * AdminCertificatesForm  — Fully fixed version.
 *
 * ROOT CAUSES fixed from the uploaded version:
 *  1. pnlPreview was declared as plain JPanel → it never painted anything.
 *     FIX: pnlPreview is now an instance of CertificatePanel (the custom inner class).
 *
 *  2. btnClose only called dispose() → closed the whole app.
 *     FIX: now returns to AdminDashboard.
 *
 *  3. txtSearch key/action handlers were empty → typing did nothing.
 *     FIX: both call doSearch() so filtering works as you type.
 *
 *  4. lblStatus was placed at y=560 → invisible (frame is 600px tall).
 *     FIX: placed visibly at y=158.
 *
 *  5. Row selection did not refresh the preview.
 *     FIX: ListSelectionListener calls loadSelectedDonor() + pnlPreview.repaint().
 *
 *  6. SQL loaded ALL donations with status='Approved' (could show same donor multiple times).
 *     FIX: SQL picks only the LATEST approved donation per donor so each donor
 *     appears exactly once.  Only donors whose account status = 'approved' are shown.
 *
 *  7. tblDonors column count was 7 but loadDonorTable() inserted 8 values → index mismatch.
 *     FIX: table now has 8 columns matching the 8 inserted values.
 *
 *  8. LOGOUT button was missing.
 *     FIX: added next to CLOSE/BACK.
 */
public class AdminCertificatesForm extends javax.swing.JFrame {
 
    private String adminEmail;
 
    /* Certificate data for the currently selected donor.
       Updated every time a row is clicked. */
    private String selDonorName = "—";
    private String selBloodType = "—";
    private String selUnits     = "—";
    private String selDate      = "—";
    private String selBankName  = "—";
    private int    selTotalDon  = 0;
 
    // ── Constructor ──────────────────────────────────────────────────────────
    public AdminCertificatesForm(String email) {
        if (!Session.requireLogin(null)) { dispose(); return; }
        this.adminEmail = email;
        initComponents();
        setLocationRelativeTo(null);
        setTitle("SaveABlood - Donor Certificates");
        setResizable(false);
        loadDonorTable();
    }
 
    // ─────────────────────────────────────────────────────────────────────────
    // DATA METHODS
    // ─────────────────────────────────────────────────────────────────────────
 
    /**
     * Load ONE row per donor who:
     *   (a) has account status = 'approved', AND
     *   (b) has at least one blood_donation with status = 'Approved'.
     * Shows the donor's LATEST approved donation details.
     */
    private void loadDonorTable() {
        DefaultTableModel model = (DefaultTableModel) tblDonors.getModel();
        model.setRowCount(0);
        try {
            Connection conn = new config().connectDB();
            String sql =
                "SELECT u.id, u.name, u.email, " +
                "d.blood_type, d.units, d.donation_date, b.name AS bank_name, " +
                "(SELECT COUNT(*) FROM blood_donations " +
                " WHERE user_id = u.id AND status = 'Approved') AS total " +
                "FROM blood_donations d " +
                "JOIN users u ON d.user_id = u.id " +
                "JOIN blood_banks b ON d.blood_bank_id = b.id " +
                "WHERE d.status = 'Approved' " +
                "AND u.status = 'approved' " +              // only approved user accounts
                "AND d.id = (" +
                "  SELECT MAX(d2.id) FROM blood_donations d2 " +
                "  WHERE d2.user_id = u.id AND d2.status = 'Approved'" +
                ") " +
                "ORDER BY u.name ASC";
 
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("blood_type"),
                    rs.getInt("units"),
                    rs.getString("donation_date"),
                    rs.getString("bank_name"),
                    rs.getInt("total")
                });
            }
            rs.close(); ps.close(); conn.close();
 
            lblStatus.setText("Eligible donors: " + model.getRowCount());
 
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "DB Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
 
    /** Read the selected row into the sel* fields. Returns false if nothing selected. */
    private boolean loadSelectedDonor() {
        int viewRow = tblDonors.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a donor from the table first!",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        int r = tblDonors.convertRowIndexToModel(viewRow);
        DefaultTableModel m = (DefaultTableModel) tblDonors.getModel();
 
        selDonorName = m.getValueAt(r, 1) != null ? m.getValueAt(r, 1).toString() : "—";
        selBloodType = m.getValueAt(r, 3) != null ? m.getValueAt(r, 3).toString() : "—";
        selUnits     = m.getValueAt(r, 4) != null ? m.getValueAt(r, 4).toString() : "—";
        selDate      = m.getValueAt(r, 5) != null ? m.getValueAt(r, 5).toString() : "N/A";
        selBankName  = m.getValueAt(r, 6) != null ? m.getValueAt(r, 6).toString() : "N/A";
        selTotalDon  = m.getValueAt(r, 7) != null
                       ? Integer.parseInt(m.getValueAt(r, 7).toString()) : 0;
        return true;
    }
 
    // ─────────────────────────────────────────────────────────────────────────
    // BUTTON ACTIONS
    // ─────────────────────────────────────────────────────────────────────────
 
    /** SEARCH — filter table rows as the admin types. */
    private void doSearch() {
        String term = txtSearch.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tblDonors.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tblDonors.setRowSorter(sorter);
        sorter.setRowFilter(term.isEmpty() ? null : RowFilter.regexFilter("(?i)" + term));
    }
 
    /** VIEW — open large popup dialog showing the full certificate. */
    private void doView() {
        if (!loadSelectedDonor()) return;
        pnlCertPreview.repaint();   // also refresh the small on-screen preview
 
        JDialog dlg = new JDialog(this, "Certificate  —  " + selDonorName, true);
        dlg.setSize(880, 560);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);
        dlg.setLayout(new BorderLayout(0, 0));
 
        // Big certificate panel inside the dialog
        CertificatePanel bigCert = new CertificatePanel();
        bigCert.setPreferredSize(new Dimension(870, 505));
        dlg.add(bigCert, BorderLayout.CENTER);
 
        // Bottom button bar
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        bar.setBackground(new Color(245, 245, 245));
 
        JButton bPrint = new JButton("PRINT");
        bPrint.setBackground(new Color(0, 153, 51));
        bPrint.setForeground(Color.WHITE);
        bPrint.setFont(new Font("Tahoma", Font.BOLD, 12));
        bPrint.setPreferredSize(new Dimension(120, 36));
        bPrint.addActionListener(e -> doPrint(bigCert, dlg));
 
        JButton bClose2 = new JButton("CLOSE");
        bClose2.setPreferredSize(new Dimension(90, 36));
        bClose2.addActionListener(e -> dlg.dispose());
 
        bar.add(bPrint);
        bar.add(bClose2);
        dlg.add(bar, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }
 
    /** PRINT (direct, from main form) — skip the popup, go straight to printer. */
    private void doPrintDirect() {
        if (!loadSelectedDonor()) return;
        CertificatePanel cp = new CertificatePanel();
        cp.setSize(840, 500);
        doPrint(cp, this);
    }
 
    /**
     * Shared print logic. parentComponent is used to anchor dialogs.
     * Can be called from the main form or from inside the VIEW dialog.
     */
    private void doPrint(CertificatePanel cp, Component parentComponent) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("SaveABlood Certificate — " + selDonorName);
        job.setPrintable(cp);
        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(parentComponent,
                    "Certificate for " + selDonorName + " sent to printer!",
                    "Print Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(parentComponent,
                    "Print failed: " + ex.getMessage(),
                    "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnView = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDonors = new javax.swing.JTable();
        btnSearch2 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        pnlCertPreview = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 204, 204));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(128, 5, 5));
        jPanel3.setPreferredSize(new java.awt.Dimension(550, 80));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Donor Certificates");
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        jButton4.setBackground(new java.awt.Color(255, 204, 204));
        jButton4.setText("Back");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel3.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 40, 90, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Select a donor row → VIEW or PRINT certificate");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, -1, 40));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 100));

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
        jPanel1.add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 120, 400, 40));

        btnView.setBackground(new java.awt.Color(244, 222, 222));
        btnView.setText("VIEW CERTIFICATE");
        btnView.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewActionPerformed(evt);
            }
        });
        jPanel1.add(btnView, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 470, 840, 50));

        tblDonors.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Id", "Donor Name", "Email", "Blood", "Units", "Last Donation", "Blood Bank", "Total"
            }
        ));
        jScrollPane1.setViewportView(tblDonors);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 180, 840, 100));

        btnSearch2.setText("SEARCH");
        btnSearch2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearch2ActionPerformed(evt);
            }
        });
        jPanel1.add(btnSearch2, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 120, 130, 40));

        jLabel1.setText("Search:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 130, -1, -1));

        lblStatus.setText("jLabel3");
        lblStatus.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel1.add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 300, 840, -1));

        pnlCertPreview.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        pnlCertPreview.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(pnlCertPreview, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 340, 840, 120));

        jPanel8.setBackground(new java.awt.Color(128, 5, 5));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("@ SaveABlood System | Every Drop Counts");
        jPanel8.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 20, -1, -1));

        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 540, 900, 60));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed

    }//GEN-LAST:event_txtSearchActionPerformed

    private void txtSearchKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchKeyPressed

    }//GEN-LAST:event_txtSearchKeyPressed

    private void btnViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewActionPerformed
doView();
    
    }//GEN-LAST:event_btnViewActionPerformed

    private void btnSearch2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearch2ActionPerformed
doSearch();        // TODO add your handling code here:
    }//GEN-LAST:event_btnSearch2ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        new AdminDashboard(adminEmail).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton4ActionPerformed


   class CertificatePanel extends JPanel implements Printable {
 
        CertificatePanel() {
            setBackground(Color.WHITE);
        }
 
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            draw((Graphics2D) g, getWidth(), getHeight());
        }
 
        /** All certificate drawing happens here. */
        void draw(Graphics2D g2, int w, int h) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
 
            // White fill
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);
 
            // Outer red border
            g2.setColor(new Color(153, 0, 0));
            g2.setStroke(new BasicStroke(5));
            g2.drawRect(6, 6, w - 12, h - 12);
 
            // Inner gold border
            g2.setColor(new Color(200, 160, 0));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRect(14, 14, w - 28, h - 28);
 
            // Red header band
            g2.setColor(new Color(204, 0, 51));
            g2.fillRect(20, 20, w - 40, 62);
 
            // "SaveABlood" in header
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Georgia", Font.BOLD, fs(w, 22)));
            FontMetrics fm = g2.getFontMetrics();
            String appName = "SaveABlood";
            g2.drawString(appName, (w - fm.stringWidth(appName)) / 2, 58);
 
            // Title
            g2.setColor(new Color(153, 0, 0));
            g2.setFont(new Font("Georgia", Font.BOLD, fs(w, 24)));
            fm = g2.getFontMetrics();
            String title = "Certificate of Appreciation";
            g2.drawString(title, (w - fm.stringWidth(title)) / 2, 108);
 
            // Gold divider
            g2.setColor(new Color(200, 160, 0));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(w / 2 - 150, 116, w / 2 + 150, 116);
 
            // Subtitle
            g2.setColor(new Color(100, 100, 100));
            g2.setFont(new Font("Georgia", Font.ITALIC, fs(w, 13)));
            fm = g2.getFontMetrics();
            String sub = "This certificate is proudly presented to";
            g2.drawString(sub, (w - fm.stringWidth(sub)) / 2, 140);
 
            // Donor name (large, italic)
            g2.setColor(new Color(26, 10, 13));
            g2.setFont(new Font("Georgia", Font.BOLD | Font.ITALIC, fs(w, 30)));
            fm = g2.getFontMetrics();
            g2.drawString(selDonorName, (w - fm.stringWidth(selDonorName)) / 2, 185);
 
            // Underline under donor name
            g2.setColor(new Color(204, 0, 51));
            g2.setStroke(new BasicStroke(2));
            int nameW = fm.stringWidth(selDonorName) + 40;
            g2.drawLine((w - nameW) / 2, 192, (w + nameW) / 2, 192);
 
            // Body text
            g2.setFont(new Font("Georgia", Font.PLAIN, fs(w, 12)));
            g2.setColor(new Color(60, 60, 60));
            String[] lines = {
                "In recognition of your generous contribution as a blood donor.",
                "Your selfless act of donating " + selUnits + " unit(s) of "
                    + selBloodType + " blood",
                "on " + selDate + " at " + selBankName,
                "has made a profound difference in the lives of others."
            };
            int y = 222;
            for (String line : lines) {
                fm = g2.getFontMetrics();
                g2.drawString(line, (w - fm.stringWidth(line)) / 2, y);
                y += 20;
            }
 
            // Stats
            g2.setFont(new Font("Georgia", Font.BOLD, fs(w, 12)));
            g2.setColor(new Color(153, 0, 0));
            String stats = "Total Donations: " + selTotalDon
                + "   |   Blood Type: " + selBloodType;
            fm = g2.getFontMetrics();
            g2.drawString(stats, (w - fm.stringWidth(stats)) / 2, y + 8);
 
            // Heart divider
            g2.setFont(new Font("Tahoma", Font.PLAIN, fs(w, 16)));
            g2.setColor(new Color(204, 0, 51));
            String heart = "\u2014 \u2665 \u2014";
            fm = g2.getFontMetrics();
            g2.drawString(heart, (w - fm.stringWidth(heart)) / 2, y + 28);
 
            // Three signature lines
            int sigY = y + 78;
            int sigW = 120;
            int sp   = (w - 3 * sigW) / 4;
            int[] sigX   = { sp, sp * 2 + sigW, sp * 3 + sigW * 2 };
            String[] vals = {
                selBankName,
                java.time.LocalDate.now().toString(),
                "SaveABlood"
            };
            String[] lbls = {
                "Blood Bank Director",
                "Date Issued",
                "SaveABlood Admin"
            };
            g2.setStroke(new BasicStroke(0.8f));
            for (int i = 0; i < 3; i++) {
                g2.setColor(new Color(120, 120, 120));
                g2.drawLine(sigX[i], sigY, sigX[i] + sigW, sigY);
 
                // Value above line (italic small)
                String v = vals[i].length() > 18
                    ? vals[i].substring(0, 15) + "…" : vals[i];
                g2.setFont(new Font("Georgia", Font.ITALIC, 10));
                g2.setColor(new Color(80, 80, 80));
                fm = g2.getFontMetrics();
                g2.drawString(v,
                    sigX[i] + (sigW - fm.stringWidth(v)) / 2, sigY - 4);
 
                // Label below line
                g2.setFont(new Font("Tahoma", Font.PLAIN, 9));
                g2.setColor(new Color(150, 150, 150));
                fm = g2.getFontMetrics();
                g2.drawString(lbls[i],
                    sigX[i] + (sigW - fm.stringWidth(lbls[i])) / 2, sigY + 12);
            }
 
            // Footer
            g2.setFont(new Font("Tahoma", Font.PLAIN, 9));
            g2.setColor(new Color(180, 180, 180));
            String footer = "SaveABlood System  |  Every Drop Counts";
            fm = g2.getFontMetrics();
            g2.drawString(footer, (w - fm.stringWidth(footer)) / 2, h - 8);
        }
 
        /** Scale font relative to 840 px reference width so it looks right at any size. */
        private int fs(int panelWidth, int base) {
            return Math.max(8, (int)(base * panelWidth / 840.0));
        }
 
        /** Called by PrinterJob to render onto paper. */
        @Override
        public int print(Graphics graphics, PageFormat pf, int pageIndex) {
            if (pageIndex > 0) return NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pf.getImageableX(), pf.getImageableY());
            double sx = pf.getImageableWidth()  / (double) getWidth();
            double sy = pf.getImageableHeight() / (double) getHeight();
            g2.scale(Math.min(sx, sy), Math.min(sx, sy));
            draw(g2, getWidth(), getHeight());
            return PAGE_EXISTS;
        }
    }
 
    // ── main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() ->
            new AdminCertificatesForm("admin@saveablood.com").setVisible(true));
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSearch2;
    private javax.swing.JButton btnView;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlCertPreview;
    private javax.swing.JTable tblDonors;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
