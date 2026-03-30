package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class PhantomReadDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Phantom Read Demo ---");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION (REPEATABLE READ)");
                PreparedStatement ps1 = connA.prepareStatement("SELECT COUNT(*) FROM employees WHERE department_id = 5");
                ResultSet rs1 = ps1.executeQuery();
                int firstCount = rs1.next() ? rs1.getInt(1) : -1;
                LogManager.log("[A] First count: " + firstCount);
                Thread.sleep(2000); // Wait for B to insert
                PreparedStatement ps2 = connA.prepareStatement("SELECT COUNT(*) FROM employees WHERE department_id = 5");
                ResultSet rs2 = ps2.executeQuery();
                int secondCount = rs2.next() ? rs2.getInt(1) : -1;
                LogManager.log("[A] Second count: " + secondCount);
                connA.commit();
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(1000); // Ensure A counts before B inserts
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setAutoCommit(false);
                    LogManager.log("[B] BEGIN TRANSACTION");
                    PreparedStatement ps = connB.prepareStatement("INSERT INTO employees (name, department_id, salary) VALUES ('Angajat Nou', 5, 4000)");
                    ps.executeUpdate();
                    connB.commit();
                    LogManager.log("[B] Inserted new employee and committed");
                }
            } catch (Exception e) {
                LogManager.log("[B] Error: " + e.getMessage());
            }
        });
        tA.start();
        tB.start();
    }
}
