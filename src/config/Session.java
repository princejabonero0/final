package config;

/**
 * Session - Singleton class for managing logged-in user session.
 * Populated by config.authenticate() on successful login.
 * Call Session.logout() on logout, and Session.requireLogin(frame) to guard forms.
 */
public class Session {

    private static Session instance;

    private int    id;
    private String name;
    private String email;
    private String type; // "admin" or "user"

    private Session() {}

    public static synchronized Session getInstance() {
        if (instance == null) instance = new Session();
        return instance;
    }

    /** Returns true when a user is currently logged in. */
    public static boolean isLoggedIn() {
        return instance != null && instance.email != null && !instance.email.isEmpty();
    }

    /**
     * Guard method — call at the top of every protected form constructor.
     * If nobody is logged in, opens LoginForm, disposes the current frame, and returns false.
     *
     * Usage:
     *   if (!Session.requireLogin(this)) return;
     */
    public static boolean requireLogin(javax.swing.JFrame frame) {
        if (!isLoggedIn()) {
            new forms.LoginForm().setVisible(true);
            if (frame != null) frame.dispose();
            return false;
        }
        return true;
    }

    /** Clears session on logout. */
    public static void logout() {
        instance = null;
        // Also clear legacy static fields
        config.session_id   = 0;
        config.session_name = null;
        config.session_type = null;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int    getId()    { return id; }
    public void   setId(int id) { this.id = id; }

    public String getName()  { return name; }
    public void   setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void   setEmail(String email) { this.email = email; }

    public String getType()  { return type; }
    public void   setType(String type) { this.type = type; }

    public boolean isAdmin() { return "admin".equals(type); }

    /**
     * Convenience method — sets all session fields in one call after login.
     * Also syncs legacy static fields in config so existing code keeps working.
     */
    public void setUser(int id, String name, String email, String type) {
        this.id    = id;
        this.name  = name;
        this.email = email;
        this.type  = type;
        config.session_id   = id;
        config.session_name = name;
        config.session_type = type;
    }
}