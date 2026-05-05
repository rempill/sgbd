package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class LostUpdateDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Lost Update Demo ---");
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
                int salaryA = readSalary(connA, "A");
                int newSalaryA = salaryA + 1000;
                LogManager.log("[A] Calculated new salary: " + newSalaryA);
                Thread.sleep(2000);
                updateSalary(connA, newSalaryA);
                connA.commit();
                LogManager.log("[A] Updated salary to " + newSalaryA + " and committed");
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
                    int salaryB = readSalary(connB, "B");
                    int newSalaryB = salaryB + 500;
                    LogManager.log("[B] Calculated new salary: " + newSalaryB);
                    updateSalary(connB, newSalaryB);
                    connB.commit();
                    LogManager.log("[B] Updated salary to " + newSalaryB + " and committed");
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
                connA.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                LogManager.log("[A] BEGIN TRANSACTION (SERIALIZABLE)");
                int salaryA = readSalary(connA, "A");
                int newSalaryA = salaryA + 1000;
                LogManager.log("[A] Calculated new salary: " + newSalaryA);
                Thread.sleep(2000);
                updateSalary(connA, newSalaryA);
                connA.commit();
                LogManager.log("[A] Updated salary to " + newSalaryA + " and committed");
            } catch (Exception e) {
                LogManager.log("[A] Error: " + e.getMessage());
            }
        });
        Thread tB = new Thread(() -> {
            try {
                Thread.sleep(1000);
                try (Connection connB = DatabaseManager.getConnection()) {
                    connB.setAutoCommit(false);
                    connB.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                    LogManager.log("[B] BEGIN TRANSACTION (SERIALIZABLE)");
                    int salaryB = readSalary(connB, "B");
                    int newSalaryB = salaryB + 500;
                    LogManager.log("[B] Calculated new salary: " + newSalaryB);
                    updateSalary(connB, newSalaryB);
                    connB.commit();
                    LogManager.log("[B] Updated salary to " + newSalaryB + " and committed");
                }
            } catch (Exception e) {
                LogManager.log("[B] Error: " + e.getMessage());
            }
        });
        tA.start();
        tB.start();
        joinQuietly(tA, tB);
    }

    private static int readSalary(Connection conn, String label) throws SQLException {
        try (PreparedStatement ps1 = conn.prepareStatement("SELECT salary FROM employees WHERE id = 1")) {
            ResultSet rs1 = ps1.executeQuery();
            int salary = rs1.next() ? rs1.getInt(1) : -1;
            LogManager.log("[" + label + "] Read salary: " + salary);
            return salary;
        }
    }

    private static void updateSalary(Connection conn, int salary) throws SQLException {
        try (PreparedStatement ps2 = conn.prepareStatement("UPDATE employees SET salary = ? WHERE id = 1")) {
            ps2.setInt(1, salary);
            ps2.executeUpdate();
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
