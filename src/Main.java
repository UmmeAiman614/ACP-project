import db.DBConnection;
import ui.LoginFrame;
import utils.UIStyle;

import javax.swing.*;
import java.awt.*;

/**
 * Main - Application Entry Point
 * SkyWing Airline Reservation and Management System
 *
 * Run: javac -cp "lib/*;src" src/**\/**.java -d out
 *      java  -cp "lib/*;out"  Main
 */
public class Main {

    public static void main(String[] args) {

        // ── 1. Set default theme ──────────────────────────────────────
        UIStyle.setTheme(UIStyle.Theme.DARK);

        // ── 2. Apply system/Nimbus Look & Feel ───────────────────────
        try {
            // Prefer Nimbus for a cleaner baseline on all platforms
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("Could not set Look and Feel: " + ex.getMessage());
            }
        }

        // ── 3. Override global UI defaults to match our dark palette ──
        UIStyle.applyGlobalDefaults();

        // ── 4. Anti-aliasing for all text ─────────────────────────────
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // ── 5. Test DB connection (non-blocking) ─────────────────────
        SwingWorker<Boolean, Void> dbTest = new SwingWorker<>() {
            @Override protected Boolean doInBackground() {
                return DBConnection.testConnection();
            }
            @Override protected void done() {
                try {
                    if (!get()) {
                        SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(null,
                                "<html><b>⚠ Database Connection Warning</b><br><br>" +
                                "Could not connect to MySQL at localhost:3306.<br>" +
                                "Please ensure XAMPP is running and the database<br>" +
                                "<b>skywing_system</b> has been imported from:<br>" +
                                "<code>database/skywing_system.sql</code><br><br>" +
                                "You may still browse the UI, but data operations will fail.</html>",
                                "Database Not Connected",
                                JOptionPane.WARNING_MESSAGE));
                    }
                } catch (Exception ignored) {}
            }
        };
        dbTest.execute();

        // ── 6. Launch on EDT ─────────────────────────────────────────
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
