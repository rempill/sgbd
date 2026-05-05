package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class NonRepeatableReadDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Non-Repeatable Read Demo ---");
        runPermissivePhase();
        runStrictPhase();
        LogManager.log(sgbd.lab2.db.DatabaseManager.getEmployeesTableString());
    }

    private static void runPermissivePhase() {
        LogManager.log("[Phase 1] Permissive/default behavior");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION (READ COMMITTED)");
                try (PreparedStatement ps1 = connA.prepareStatement("SELECT salary FROM employees WHERE id = 1")) {
                    ResultSet rs1 = ps1.executeQuery();
                    int firstSalary = rs1.next() ? rs1.getInt(1) : -1;
                    LogManager.log("[A] First read: " + firstSalary);
                }
                Thread.sleep(2000);
                try (PreparedStatement ps2 = connA.prepareStatement("SELECT salary FROM employees WHERE id = 1")) {
                    ResultSet rs2 = ps2.executeQuery();
                    int secondSalary = rs2.next() ? rs2.getInt(1) : -1;
                    LogManager.log("[A] Second read: " + secondSalary);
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
                    try (PreparedStatement ps = connB.prepareStatement("UPDATE employees SET salary = 12000 WHERE id = 1")) {
                        ps.executeUpdate();
                    }
                    connB.commit();
                    LogManager.log("[B] Updated salary to 12000 and committed");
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
                connA.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION (REPEATABLE READ)");
                try (PreparedStatement ps1 = connA.prepareStatement("SELECT salary FROM employees WHERE id = 1")) {
                    ResultSet rs1 = ps1.executeQuery();
                    int firstSalary = rs1.next() ? rs1.getInt(1) : -1;
                    LogManager.log("[A] First read: " + firstSalary);
                }
                Thread.sleep(2000);
                try (PreparedStatement ps2 = connA.prepareStatement("SELECT salary FROM employees WHERE id = 1")) {
                    ResultSet rs2 = ps2.executeQuery();
                    int secondSalary = rs2.next() ? rs2.getInt(1) : -1;
                    LogManager.log("[A] Second read: " + secondSalary);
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
                    try (PreparedStatement ps = connB.prepareStatement("UPDATE employees SET salary = 13000 WHERE id = 1")) {
                        ps.executeUpdate();
                    }
                    connB.commit();
                    LogManager.log("[B] Updated salary to 13000 and committed");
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
