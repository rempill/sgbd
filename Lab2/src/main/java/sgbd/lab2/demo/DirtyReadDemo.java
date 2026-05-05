package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class DirtyReadDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Dirty Read Demo ---");
        runPermissivePhase();
        runStrictPhase();
        LogManager.log(sgbd.lab2.db.DatabaseManager.getEmployeesTableString());
    }

    private static void runPermissivePhase() {
        LogManager.log("[Phase 1] Permissive/default behavior");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION");
                try (PreparedStatement ps = connA.prepareStatement("UPDATE employees SET salary = 10000 WHERE id = 1")) {
                    ps.executeUpdate();
                }
                LogManager.log("[A] Salary updated to 10000 (not committed)");
                Thread.sleep(2000);
                connA.rollback();
                LogManager.log("[A] Rollback performed!");
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(500);
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setTransactionIsolation(Connection.TRANSACTION_READ_UNCOMMITTED);
                    connB.setAutoCommit(false);
                    LogManager.log("[B] BEGIN TRANSACTION (READ UNCOMMITTED)");
                    try (PreparedStatement ps = connB.prepareStatement("SELECT salary FROM employees WHERE id = 1")) {
                        ResultSet rs = ps.executeQuery();
                        if (rs.next()) {
                            LogManager.log("[B] Read salary: " + rs.getInt(1));
                        }
                    }
                    connB.commit();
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
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION");
                try (PreparedStatement ps = connA.prepareStatement("UPDATE employees SET salary = 11000 WHERE id = 1")) {
                    ps.executeUpdate();
                }
                LogManager.log("[A] Salary updated to 11000 (not committed)");
                Thread.sleep(2000);
                connA.rollback();
                LogManager.log("[A] Rollback performed!");
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(500);
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                    connB.setAutoCommit(false);
                    LogManager.log("[B] BEGIN TRANSACTION (SERIALIZABLE)");
                    try (PreparedStatement ps = connB.prepareStatement("SELECT salary FROM employees WHERE id = 1")) {
                        ResultSet rs = ps.executeQuery();
                        if (rs.next()) {
                            LogManager.log("[B] Read salary: " + rs.getInt(1));
                        }
                    }
                    connB.commit();
                    LogManager.log("[B] COMMIT");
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
