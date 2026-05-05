package sgbd.lab2.db;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:lab2demo.db";

    public static Connection getConnection() throws SQLException {
       return DriverManager.getConnection("jdbc:postgresql://localhost:5432/sgbd_lab2_demo", "postgres", "mihai222");
    }

    public static void setupSchema() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS employees (id SERIAL PRIMARY KEY, name TEXT, department_id INTEGER, salary INTEGER)");
        }
    }

    public static void resetData() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM employees");
            stmt.executeUpdate("ALTER SEQUENCE employees_id_seq RESTART WITH 1");
            stmt.executeUpdate("INSERT INTO employees (name, department_id, salary) VALUES ('Alice', 5, 5000), ('Bob', 5, 6000), ('Carol', 6, 7000)");
        }
    }

    public static String getEmployeesTableString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- Employees Table ---\n");
        sb.append(String.format("%-3s | %-10s | %-13s | %-6s\n", "ID", "Name", "Department ID", "Salary"));
        sb.append("------------------------------------------\n");
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, department_id, salary FROM employees ORDER BY id")) {
            while (rs.next()) {
                sb.append(String.format("%-3d | %-10s | %-13d | %-6d\n",
                        rs.getInt("id"), rs.getString("name"), rs.getInt("department_id"), rs.getInt("salary")));
            }
        } catch (SQLException e) {
            sb.append("[Error reading table: ").append(e.getMessage()).append("]\n");
        }
        sb.append("------------------------\n");
        return sb.toString();
    }
}
