package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class DeadlockDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Deadlock Demo ---");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION");
                PreparedStatement ps1 = connA.prepareStatement("UPDATE employees SET salary = 6000 WHERE id = 1");
                ps1.executeUpdate();
                LogManager.log("[A] Updated salary for id=1, waiting 2s");
                Thread.sleep(2000);
                PreparedStatement ps2 = connA.prepareStatement("UPDATE employees SET salary = 7000 WHERE id = 2");
                ps2.executeUpdate();
                connA.commit();
                LogManager.log("[A] Updated salary for id=2 and committed");
            } catch (SQLException e) {
                if (e.getMessage().toLowerCase().contains("deadlock")) {
                    LogManager.log("[A] Deadlock detected: " + e.getMessage());
                } else {
                    LogManager.log("[A] SQL Error: " + e.getMessage());
                }
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(500); // Ensure A locks id=1 first
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setAutoCommit(false);
                    LogManager.log("[B] BEGIN TRANSACTION");
                    PreparedStatement ps1 = connB.prepareStatement("UPDATE employees SET salary = 6000 WHERE id = 2");
                    ps1.executeUpdate();
                    LogManager.log("[B] Updated salary for id=2, waiting 2s");
                    Thread.sleep(2000);
                    PreparedStatement ps2 = connB.prepareStatement("UPDATE employees SET salary = 7000 WHERE id = 1");
                    ps2.executeUpdate();
                    connB.commit();
                    LogManager.log("[B] Updated salary for id=1 and committed");
                }
            } catch (SQLException e) {
                if (e.getMessage().toLowerCase().contains("deadlock")) {
                    LogManager.log("[B] Deadlock detected: " + e.getMessage());
                } else {
                    LogManager.log("[B] SQL Error: " + e.getMessage());
                }
            } catch (Exception e) {
                LogManager.log("[B] Error: " + e.getMessage());
            }
        });
        tA.start();
        tB.start();
    }
}
