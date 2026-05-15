package utils;

import models.Staff;

/**
 * SessionManager - Singleton Session Management
 * Tracks the currently logged-in staff member
 */
public class SessionManager {

    private static SessionManager instance;
    private Staff currentUser;
    private long loginTime;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void login(Staff staff) {
        this.currentUser = staff;
        this.loginTime = System.currentTimeMillis();
    }

    public void logout() {
        this.currentUser = null;
        this.loginTime = 0;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public Staff getCurrentUser() {
        return currentUser;
    }

    public String getCurrentUserName() {
        return currentUser != null ? currentUser.getFullName() : "Unknown";
    }

    public String getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole() : "";
    }

    public boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    public long getSessionDurationMinutes() {
        if (loginTime == 0) return 0;
        return (System.currentTimeMillis() - loginTime) / 60000;
    }
}
