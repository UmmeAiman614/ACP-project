package utils;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * ErrorHandler - Global Error Handling with JOptionPane + Custom Icons
 */
public class ErrorHandler {

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
            "<html><body style='font-family:Segoe UI;font-size:13px;'>" + message + "</body></html>",
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
            "<html><body style='font-family:Segoe UI;font-size:13px;color:#22C55E;'>" + message + "</body></html>",
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
            "<html><body style='font-family:Segoe UI;font-size:13px;'>" + message + "</body></html>",
            "Warning",
            JOptionPane.WARNING_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
            "<html><body style='font-family:Segoe UI;font-size:13px;'>" + message + "</body></html>",
            "Information",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean showConfirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(parent,
            "<html><body style='font-family:Segoe UI;font-size:13px;'>" + message + "</body></html>",
            "Confirm Action",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    /** Handle SQL exceptions with user-friendly messages */
    public static void handleSQLException(Component parent, SQLException e) {
        String userMessage;
        int errorCode = e.getErrorCode();

        if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
            userMessage = "Duplicate entry detected. A record with this information already exists.\n" +
                         "Please check for duplicate CNIC, Code, or Reference number.";
        } else if (e.getMessage() != null && e.getMessage().contains("foreign key constraint")) {
            userMessage = "Cannot delete this record as it is referenced by other records.\n" +
                         "Please remove related records first.";
        } else if (e.getMessage() != null && e.getMessage().contains("Communications link failure")) {
            userMessage = "Database connection failed.\n" +
                         "Please ensure XAMPP MySQL is running on port 3306.";
        } else if (e.getMessage() != null && e.getMessage().contains("Access denied")) {
            userMessage = "Database access denied.\n" +
                         "Check username/password in DBConnection.java (root, no password).";
        } else if (e.getMessage() != null && e.getMessage().contains("Unknown database")) {
            userMessage = "Database 'skywing_system' not found.\n" +
                         "Please import the SQL file from the database/ folder first.";
        } else {
            userMessage = "A database error occurred:\n" + e.getMessage();
        }

        System.err.println("[SQL Error " + errorCode + "]: " + e.getMessage());
        e.printStackTrace();
        showError(parent, userMessage);
    }

    /** Handle general exceptions */
    public static void handleException(Component parent, Exception e, String context) {
        System.err.println("[Error in " + context + "]: " + e.getMessage());
        e.printStackTrace();
        showError(parent, "An unexpected error occurred in " + context + ":\n" + e.getMessage());
    }
}
