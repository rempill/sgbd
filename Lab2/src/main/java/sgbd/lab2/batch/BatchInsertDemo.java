package sgbd.lab2.batch;

import javafx.application.Platform;
import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.LogManager;

import java.sql.*;

public class BatchInsertDemo {
    public static long runAutoCommit(int count) throws SQLException {
        long start = System.currentTimeMillis();
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "INSERT INTO employees (name, department_id, salary) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (int i = 0; i < count; i++) {
                    stmt.setString(1, "Employee" + i);
                    stmt.setInt(2, 10);
                    stmt.setInt(3, 1000 + i);
                    stmt.executeUpdate();
                }
            }
        }
        return System.currentTimeMillis() - start;
    }

    public static long runBatchCommit(int count, int commitEvery) throws SQLException {
        long start = System.currentTimeMillis();
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            String sql = "INSERT INTO employees (name, department_id, salary) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (int i = 0; i < count; i++) {
                    stmt.setString(1, "Employee" + i);
                    stmt.setInt(2, 10);
                    stmt.setInt(3, 1000 + i);
                    stmt.executeUpdate();
                    if ((i + 1) % commitEvery == 0) {
                        conn.commit();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return System.currentTimeMillis() - start;
    }

    public static long runSingleTransactionBatch(int count, int batchSize) throws SQLException {
        long start = System.currentTimeMillis();
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            String sql = "INSERT INTO employees (name, department_id, salary) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (int i = 0; i < count; i++) {
                    stmt.setString(1, "Employee" + i);
                    stmt.setInt(2, 10);
                    stmt.setInt(3, 1000 + i);
                    stmt.addBatch();
                    if ((i + 1) % batchSize == 0) {
                        stmt.executeBatch();
                    }
                }
                stmt.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return System.currentTimeMillis() - start;
    }

    public static void runAll(int count, int batchSize, int runs, javafx.scene.control.TableView<BatchResult> table, sgbd.lab2.ui.ChartManager chartManager) {
        Platform.runLater(() -> table.getItems().clear());
        if (chartManager != null) Platform.runLater(chartManager::clear);
        long sumAuto = 0, sumBatch = 0, sumSingle = 0;
        for (int i = 1; i <= runs; i++) {
            final int runNum = i;
            try {
                DatabaseManager.resetData();
                long t1 = runAutoCommit(count);
                DatabaseManager.resetData();
                long t2 = runBatchCommit(count, 100);
                DatabaseManager.resetData();
                long t3 = runSingleTransactionBatch(count, batchSize);
                BatchResult result = new BatchResult(runNum, t1, t2, t3);
                sumAuto += t1;
                sumBatch += t2;
                sumSingle += t3;
                Platform.runLater(() -> table.getItems().add(result));
            } catch (Exception e) {
                LogManager.log("[Batch] Run " + runNum + " error: " + e.getMessage());
            }
        }
        if (chartManager != null) {
            final long avgAuto = sumAuto / runs;
            final long avgBatch = sumBatch / runs;
            final long avgSingle = sumSingle / runs;
            Platform.runLater(() -> chartManager.setAverages(avgAuto, avgBatch, avgSingle));
        }
    }

    public static class BatchResult {
        private final int run;
        private final long autoCommitMs;
        private final long batchCommitMs;
        private final long singleTxBatchMs;

        public BatchResult(int run, long autoCommitMs, long batchCommitMs, long singleTxBatchMs) {
            this.run = run;
            this.autoCommitMs = autoCommitMs;
            this.batchCommitMs = batchCommitMs;
            this.singleTxBatchMs = singleTxBatchMs;
        }

        public int getRun() {
            return run;
        }

        public long getAutoCommitMs() {
            return autoCommitMs;
        }

        public long getBatchCommitMs() {
            return batchCommitMs;
        }

        public long getSingleTxBatchMs() {
            return singleTxBatchMs;
        }
    }
}
