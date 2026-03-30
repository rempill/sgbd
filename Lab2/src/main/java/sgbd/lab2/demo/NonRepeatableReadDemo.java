package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class NonRepeatableReadDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Non-Repeatable Read Demo ---");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION (READ COMMITTED)");
                PreparedStatement ps1 = connA.prepareStatement("SELECT salary FROM employees WHERE id = 1");
                ResultSet rs1 = ps1.executeQuery();
                int firstSalary = rs1.next() ? rs1.getInt(1) : -1;
                LogManager.log("[A] First read: " + firstSalary);
                Thread.sleep(2000); // Wait for B to update
                PreparedStatement ps2 = connA.prepareStatement("SELECT salary FROM employees WHERE id = 1");
                ResultSet rs2 = ps2.executeQuery();
                int secondSalary = rs2.next() ? rs2.getInt(1) : -1;
                LogManager.log("[A] Second read: " + secondSalary);
                connA.commit();
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(1000); // Ensure A reads before B updates
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setAutoCommit(false);
                    LogManager.log("[B] BEGIN TRANSACTION");
                    PreparedStatement ps = connB.prepareStatement("UPDATE employees SET salary = 12000 WHERE id = 1");
                    ps.executeUpdate();
                    connB.commit();
                    LogManager.log("[B] Updated salary to 12000 and committed");
                }
            } catch (Exception e) {
                LogManager.log("[B] Error: " + e.getMessage());
            }
        });
        tA.start();
        tB.start();
    }
}
