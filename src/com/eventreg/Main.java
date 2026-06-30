package com.eventreg;

import com.eventreg.db.DatabaseManager;
import com.eventreg.ui.MainWindow;

import javax.swing.*;

/**
 * Main application entry point for the Event Registration System.
 */
public class Main {
    public static void main(String[] args) {
        // Set Look and Feel to match System OS
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        // Add a shutdown hook to clean up the SQLite connection on exit
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                DatabaseManager.getInstance().close();
                System.out.println("Database connection closed on shutdown.");
            } catch (Exception ignored) {}
        }));

        // Launch Application UI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                MainWindow mainWin = new MainWindow();
                mainWin.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Fatal error starting application:\n" + e.getMessage(),
                        "Startup Failure", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
}
