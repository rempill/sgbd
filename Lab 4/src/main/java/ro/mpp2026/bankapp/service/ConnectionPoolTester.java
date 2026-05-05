package ro.mpp2026.bankapp.service;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import ro.mpp2026.bankapp.db.JpaUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class ConnectionPoolTester {

    private String dbUrl;
    private String dbUser;
    private String dbPass;
    private HikariDataSource dataSource;

    public ConnectionPoolTester() {
        loadConfigAndInitializePool();
    }

    private void loadConfigAndInitializePool() {
        try {
            // get props from JpaUtil singleton
            Map<String,Object> props=JpaUtil.getJpaProperties();

            // extract db connection info
            this.dbUrl=props.get("jakarta.persistence.jdbc.url").toString();
            this.dbUser=props.get("jakarta.persistence.jdbc.user").toString();
            this.dbPass=props.get("jakarta.persistence.jdbc.password").toString();

            // configure HikariCP
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(dbUrl);
            hikariConfig.setUsername(dbUser);
            hikariConfig.setPassword(dbPass);

            // grab pool settings from config
            hikariConfig.setMaximumPoolSize(Integer.parseInt(props.getOrDefault("hibernate.hikari.maximumPoolSize","10").toString()));
            hikariConfig.setMinimumIdle(Integer.parseInt((String) props.getOrDefault("hibernate.hikari.minimumIdle", "2")));
            hikariConfig.setConnectionTimeout(Integer.parseInt((String) props.getOrDefault("hibernate.hikari.connectionTimeout", "30000")));

            this.dataSource = new HikariDataSource(hikariConfig);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load db config: " + e.getMessage(), e);
        }
    }

    // TASK A: Overhead Measurement
    public String runPerformanceTest() {
        StringBuilder report = new StringBuilder("--- Task A: PERFORMANCE MEASUREMENT ---\n");
        try {
            // 1. without pooling ( direct JDBC )
            long startRaw = System.currentTimeMillis();
            for (int i = 0; i < 100; ++i) {
                Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                conn.close();
            }
            long endRaw = System.currentTimeMillis();
            long totalRaw = endRaw - startRaw;
            report.append(String.format("Direct JDBC ( 100 connections ): %d ms total, %.2f ms avg/conn\n",
                    totalRaw, totalRaw / 100.0));

            // 2. with HikariCP connection pooling
            long startPool = System.currentTimeMillis();
            for (int i = 0; i < 100; ++i) {
                Connection conn = dataSource.getConnection();
                conn.close();
            }
            long endPool = System.currentTimeMillis();
            long totalPool = endPool - startPool;
            report.append(String.format("HikariCP Pooling ( 100 connections ): %d ms total, %.2f ms avg/conn\n",
                    totalPool, totalPool / 100.0));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return report.toString();
    }

    // TASK B: Connection Leak
    public String runLeakTest() {
        StringBuilder report = new StringBuilder("--- TASK B: CONNECTION LEAK & REMEDY ---\n");
        report.append("PHASE 1: SIMULATING LEAK\n"); //

        List<Connection> leakedConnections = new ArrayList<>();
        int maxPoolSize = dataSource.getMaximumPoolSize();

        // 1. Simulate a connection leak by acquiring more connections than the pool can handle without closing them
        try {
            report.append("Attempting to open ").append(maxPoolSize + 2)
                    .append(" connections without closing them (Pool Max: ").append(maxPoolSize).append(")...\n");

            for (int i = 1; i <= maxPoolSize + 2; ++i) {
                report.append("Requesting connection ").append(i).append("...\n");
                Connection conn = dataSource.getConnection(); // Missing close() to simulate leak
                leakedConnections.add(conn);
                report.append("Connection ").append(i).append(" acquired.\n");
            }
        } catch (SQLException e) {
            report.append("\n!!! POOL EXHAUSTED !!!\n");
            report.append("Exception caught: ").append(e.getMessage()).append('\n');
            report.append("Reason: Connections were not closed, starving the pool. \n");
        } finally {
            // Cleanup phase to restore the pool for Phase 2
            report.append("\nCleaning up leaked connections to restore pool...\n");
            for (Connection conn : leakedConnections) {
                try { if (conn != null) conn.close(); } catch (SQLException e) { /* ignore */ }
            }
        }

        // 2. Fix the problem with correct resource management
        report.append("\nPHASE 2: Fix with Correct Resource Management\n");
        report.append("Using try-with-resources to ensure auto-closing...\n");

        int testRequests = 50;
        try {
            for (int i = 1; i <= testRequests; i++) {
                // try-with-resources handles the close() automatically
                try (Connection conn = dataSource.getConnection()) {
                    // Connection is used and immediately ready to be returned to the pool
                    if (i % 10 == 0) report.append("Successfully handled request ").append(i).append("...\n");
                }
            }
            report.append("SUCCESS: Handled ").append(testRequests)
                    .append(" requests using only a ").append(maxPoolSize).append("-slot pool.\n");
            report.append("Proper resource management (try-with-resources) prevents leaks. \n");
        } catch (SQLException e) {
            report.append("Remedy failed: ").append(e.getMessage()).append("\n");
        }

        return report.toString();
    }

    public void shutdown(){
        if(dataSource != null && !dataSource.isClosed()){
            dataSource.close();
        }
    }
}
