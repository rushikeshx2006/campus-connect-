package main;

import connection.DBConnection;
import view.LoginFrame;

import javax.swing.*;

/**
 * Main - Entry point for CampusConnect: Smart Lost and Found Management System.
 * Advanced Java Technologies (AJT) College Project.
 */
public class Main {

    public static void main(String[] args) {
        // Set Native System Look & Feel for crisp rendering
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Notice: Could not set system look and feel (" + e.getMessage() + ")");
        }

        // Print console banner
        printBanner();

        // Initialize Database Connection & Tables in background
        new Thread(() -> {
            try {
                DBConnection.getConnection();
                System.out.println("✅ [Database Status]: Connected successfully!");
                System.out.println("   Active Engine: " + DBConnection.getActiveDbType());
            } catch (Exception e) {
                System.err.println("⚠️ [Database Warning]: " + e.getMessage());
            }
        }).start();

        // Launch Login GUI on Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }

    private static void printBanner() {
        System.out.println("===============================================================");
        System.out.println(" 🎓 CampusConnect – Smart Lost and Found Management System");
        System.out.println(" Advanced Java Technologies (AJT) College Project");
        System.out.println("===============================================================");
        System.out.println(" [Default Demo Credentials]");
        System.out.println("  • Admin:   Username: admin   | Password: admin123");
        System.out.println("  • Student: Username: rahul   | Password: rahul123");
        System.out.println("===============================================================");
    }
}
