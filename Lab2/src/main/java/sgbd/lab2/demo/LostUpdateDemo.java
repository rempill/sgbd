package sgbd.lab2.demo;

import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class LostUpdateDemo {
    public static void run() {
        LogManager.clear();
        LogManager.log("--- Lost Update Demo ---");
        Thread tA = new Thread(() -> {
            try (Connection connA = DatabaseManager.getConnection()) {
                connA.setAutoCommit(false);
                LogManager.log("[A] BEGIN TRANSACTION");
                PreparedStatement ps1 = connA.prepareStatement("SELECT salary FROM employees WHERE id = 1");
                ResultSet rs1 = ps1.executeQuery();
                int salaryA = rs1.next() ? rs1.getInt(1) : -1;
                LogManager.log("[A] Read salary: " + salaryA);
                int newSalaryA = salaryA + 1000;
                LogManager.log("[A] Calculated new salary: " + newSalaryA);
                Thread.sleep(2000); // Wait for B to update
                PreparedStatement ps2 = connA.prepareStatement("UPDATE employees SET salary = ? WHERE id = 1");
                ps2.setInt(1, newSalaryA);
                ps2.executeUpdate();
                connA.commit();
                LogManager.log("[A] Updated salary to " + newSalaryA + " and committed");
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
                    PreparedStatement ps1 = connB.prepareStatement("SELECT salary FROM employees WHERE id = 1");
                    ResultSet rs1 = ps1.executeQuery();
                    int salaryB = rs1.next() ? rs1.getInt(1) : -1;
                    LogManager.log("[B] Read salary: " + salaryB);
                    int newSalaryB = salaryB + 500;
                    LogManager.log("[B] Calculated new salary: " + newSalaryB);
                    PreparedStatement ps2 = connB.prepareStatement("UPDATE employees SET salary = ? WHERE id = 1");
                    ps2.setInt(1, newSalaryB);
                    ps2.executeUpdate();
                    connB.commit();
                    LogManager.log("[B] Updated salary to " + newSalaryB + " and committed");
                }
            } catch (Exception e) {
                LogManager.log("[B] Error: " + e.getMessage());
            }
        });
        tA.start();
        tB.start();
    }
}
