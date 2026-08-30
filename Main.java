package com.reservation;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Ensure the SQLite driver class is loaded (usually automatic via
        // ServiceLoader, but explicit is safer across JDK/driver versions).
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "SQLite JDBC driver not found on classpath.\n" +
                            "Make sure sqlite-jdbc.jar is included when you run this app.",
                    "Missing Driver", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DBHelper.initializeDatabase();

        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
