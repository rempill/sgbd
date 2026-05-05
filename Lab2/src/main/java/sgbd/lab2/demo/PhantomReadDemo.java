package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class PhantomReadDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Phantom Read Demo ---");
        runPermissivePhase();
        runStrictPhase();
        LogManager.log(sgbd.lab2.db.DatabaseManager.getEmployeesTableString());
    }

    private static void runPermissivePhase() {
        LogManager.log("[Phase 1] Permissive/default behavior");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION (REPEATABLE READ)");
                try (PreparedStatement ps1 = connA.prepareStatement("SELECT COUNT(*) FROM employees WHERE department_id = 5")) {
                    ResultSet rs1 = ps1.executeQuery();
                    int firstCount = rs1.next() ? rs1.getInt(1) : -1;
                    LogManager.log("[A] First count: " + firstCount);
                }
                Thread.sleep(2000);
                try (PreparedStatement ps2 = connA.prepareStatement("SELECT COUNT(*) FROM employees WHERE department_id = 5")) {
                    ResultSet rs2 = ps2.executeQuery();
                    int secondCount = rs2.next() ? rs2.getInt(1) : -1;
                    LogManager.log("[A] Second count: " + secondCount);
                }
                connA.commit();
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(1000);
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setAutoCommit(false);
                    LogManager.log("[B] BEGIN TRANSACTION");
                    try (PreparedStatement ps = connB.prepareStatement("INSERT INTO employees (name, department_id, salary) VALUES ('Angajat Nou', 5, 4000)")) {
                        ps.executeUpdate();
                    }
                    connB.commit();
                    LogManager.log("[B] Inserted new employee and committed");
                }
            } catch (Exception e) {
                LogManager.log("[B] Error: " + e.getMessage());
            }
        });
        tA.start();
        tB.start();
        joinQuietly(tA, tB);
    }

    private static void runStrictPhase() {
        LogManager.log("[Phase 2] Strict isolation / prevented case");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION (SERIALIZABLE)");
                try (PreparedStatement ps1 = connA.prepareStatement("SELECT COUNT(*) FROM employees WHERE department_id = 5")) {
                    ResultSet rs1 = ps1.executeQuery();
                    int firstCount = rs1.next() ? rs1.getInt(1) : -1;
                    LogManager.log("[A] First count: " + firstCount);
                }
                Thread.sleep(2000);
                try (PreparedStatement ps2 = connA.prepareStatement("SELECT COUNT(*) FROM employees WHERE department_id = 5")) {
                    ResultSet rs2 = ps2.executeQuery();
                    int secondCount = rs2.next() ? rs2.getInt(1) : -1;
                    LogManager.log("[A] Second count: " + secondCount);
                }
                connA.commit();
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(1000);
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setAutoCommit(false);
                    LogManager.log("[B] BEGIN TRANSACTION");
                    try (PreparedStatement ps = connB.prepareStatement("INSERT INTO employees (name, department_id, salary) VALUES ('Angajat Nou 2', 5, 4200)")) {
                        ps.executeUpdate();
                    }
                    connB.commit();
                    LogManager.log("[B] Inserted new employee and committed");
                }
            } catch (Exception e) {
                LogManager.log("[B] Error: " + e.getMessage());
            }
        });
        tA.start();
        tB.start();
        joinQuietly(tA, tB);
    }

    private static void joinQuietly(Thread... threads) {
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
