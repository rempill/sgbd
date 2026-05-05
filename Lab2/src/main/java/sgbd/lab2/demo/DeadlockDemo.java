package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class DeadlockDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Deadlock Demo ---");
        runDeadlockPhase();
        runCorrectOrderPhase();
        LogManager.log(sgbd.lab2.db.DatabaseManager.getEmployeesTableString());
    }

    private static void runDeadlockPhase() {
        LogManager.log("[Phase 1] Deadlock scenario (opposite lock order)");
        Thread tA = new Thread(() -> runWorker("A", 1, 2, 2000));
        Thread tB = new Thread(() -> runWorker("B", 2, 1, 2000));
        tA.start();
        tB.start();
        joinQuietly(tA, tB);
    }

    private static void runCorrectOrderPhase() {
        LogManager.log("[Phase 2] Correct lock order (no deadlock)");
        Thread tA = new Thread(() -> runWorker("A", 1, 2, 2000));
        Thread tB = new Thread(() -> runWorker("B", 1, 2, 2000));
        tA.start();
        tB.start();
        joinQuietly(tA, tB);
    }

    private static void runWorker(String label, int firstId, int secondId, long waitMs) {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            LogManager.log("[" + label + "] BEGIN TRANSACTION");

            updateSalary(conn, label, firstId, label.equals("A") ? 6000 : 6500);
            LogManager.log("[" + label + "] Updated salary for id=" + firstId + ", waiting 2s");
            Thread.sleep(waitMs);

            try {
                updateSalary(conn, label, secondId, label.equals("A") ? 7000 : 7500);
                conn.commit();
                LogManager.log("[" + label + "] Updated salary for id=" + secondId + " and committed");
            } catch (SQLException e) {
                handleSqlException(conn, label, e);
            }
        } catch (Exception e) {
            LogManager.log("[" + label + "] Error: " + e.getMessage());
        }
    }

    private static void updateSalary(Connection conn, String label, int id, int salary) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE employees SET salary = ? WHERE id = ?")) {
            ps.setInt(1, salary);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private static void handleSqlException(Connection conn, String label, SQLException e) {
        try {
            conn.rollback();
        } catch (SQLException rollbackEx) {
            LogManager.log("[" + label + "] Rollback error: " + rollbackEx.getMessage());
        }
        String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        if (message.contains("deadlock")) {
            LogManager.log("[" + label + "] Deadlock detected: " + e.getMessage());
        } else {
            LogManager.log("[" + label + "] SQL Error: " + e.getMessage());
        }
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
