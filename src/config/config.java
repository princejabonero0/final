package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import net.proteanit.sql.DbUtils;

public class config {

    // Legacy static session fields (kept for backward compatibility)
    public static int    session_id;
    public static String session_name;
    public static String session_type;

    // ── DB Connection ─────────────────────────────────────────────────────────

    public static Connection connectDB() {
        Connection con = null;
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection("jdbc:sqlite:db.db");
            System.out.println("Connection Successful");
        } catch (Exception e) {
            System.out.println("Connection Failed: " + e);
        }
        return con;
    }

    // ── CRUD helpers ──────────────────────────────────────────────────────────

    public void addRecord(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) pstmt.setObject(i + 1, values[i]);
            pstmt.executeUpdate();
            System.out.println("Record added successfully!");
        } catch (SQLException e) {
            // Propagate so callers can catch UNIQUE violations etc.
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public int addRecordWithId(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < values.length; i++) pstmt.setObject(i + 1, values[i]);
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("Error adding record: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Authenticates a user. On success, populates BOTH the legacy static fields
     * AND the Session singleton so all parts of the app can access session data.
     *
     * @return user type string ("admin" / "user") or null on failure
     */
    public String authenticate(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) pstmt.setObject(i + 1, values[i]);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // ── Legacy static fields ──────────────────────────────
                    session_id   = rs.getInt("id");
                    session_name = rs.getString("name");
                    session_type = rs.getString("type");

                    // ── Session singleton (modern approach) ───────────────
                    // The SQL query must SELECT id, name, type; email is passed as values[0]
                    Session s = Session.getInstance();
                    s.setId(session_id);
                    s.setName(session_name);
                    s.setType(session_type);
                    // values[0] is the email passed to the authenticate call
                    if (values.length > 0) s.setEmail(values[0].toString());

                    return session_type;
                }
            }
        } catch (SQLException e) {
            System.out.println("Login Error: " + e.getMessage());
        }
        return null;
    }

    public void displayData(String sql, javax.swing.JTable table) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            table.setModel(DbUtils.resultSetToTableModel(rs));
        } catch (SQLException e) {
            System.out.println("Error displaying data: " + e.getMessage());
        }
    }

    public void updateRecord(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) pstmt.setObject(i + 1, values[i]);
            pstmt.executeUpdate();
            System.out.println("Record updated successfully!");
        } catch (SQLException e) {
            System.out.println("Error updating record: " + e.getMessage());
        }
    }

    public void deleteRecord(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) pstmt.setObject(i + 1, values[i]);
            pstmt.executeUpdate();
            System.out.println("Record deleted successfully!");
        } catch (SQLException e) {
            System.out.println("Error deleting record: " + e.getMessage());
        }
    }

    public ResultSet getData(String sql, Object... values) {
        try {
            Connection conn = connectDB();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            for (int i = 0; i < values.length; i++) pstmt.setObject(i + 1, values[i]);
            return pstmt.executeQuery();
        } catch (SQLException e) {
            System.out.println("Error getting data: " + e.getMessage());
        }
        return null;
    }
}