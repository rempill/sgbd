package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class DirtyReadDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Dirty Read Demo ---");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION");
                PreparedStatement ps = connA.prepareStatement("UPDATE employees SET salary = 10000 WHERE id = 1");
                ps.executeUpdate();
                LogManager.log("[A] Salary updated to 10000 (not committed)");
                Thread.sleep(2000); // Wait for B to read
                connA.rollback();
                LogManager.log("[A] Rollback performed!");
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(500); // Ensure A updates before B reads
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setTransactionIsolation(Connection.TRANSACTION_READ_UNCOMMITTED);
                    connB.setAutoCommit(false);
                    LogManager.log("[B] BEGIN TRANSACTION (READ UNCOMMITTED)");
                    PreparedStatement ps = connB.prepareStatement("SELECT salary FROM employees WHERE id = 1");
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        int salary = rs.getInt(1);
                        LogManager.log("[B] Read salary: " + salary);
                    }
                    connB.commit();
                }
            } catch (Exception e) {
                LogManager.log("[B] Error: " + e.getMessage());
            }
        });
        tA.start();
        tB.start();
    }
}
