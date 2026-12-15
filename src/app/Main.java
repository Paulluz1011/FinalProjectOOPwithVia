package app;

import javax.swing.SwingUtilities;
import ui.AttendanceFrame;
import database.DatabaseConnection;
import database.DatabaseInitializer;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            DatabaseInitializer.initialize(conn);
            conn.close();
        } catch (Exception e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
        SwingUtilities.invokeLater(() -> new AttendanceFrame().setVisible(true));
    }
}
