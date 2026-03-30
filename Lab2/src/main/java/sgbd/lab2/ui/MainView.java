package sgbd.lab2.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import sgbd.lab2.batch.BatchInsertDemo;
import sgbd.lab2.batch.BatchInsertDemo.BatchResult;
import sgbd.lab2.db.DatabaseManager;
import sgbd.lab2.ui.ChartManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainView extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            DatabaseManager.setupSchema();
            DatabaseManager.resetData();
        } catch (Exception e) {
            LogManager.log("DB setup/reset error: " + e.getMessage());
        }
        VBox root = new VBox(10);
        HBox buttonBar = new HBox(10);
        Button btnDirtyRead = new Button("Dirty Read");
        Button btnNonRepeatableRead = new Button("Non-Repeatable Read");
        Button btnPhantomRead = new Button("Phantom Read");
        Button btnLostUpdate = new Button("Lost Update");
        Button btnDeadlock = new Button("Deadlock");
        Button btnBatchInsert = new Button("Batch Insert Performance");
        buttonBar.getChildren().addAll(
            btnDirtyRead, btnNonRepeatableRead, btnPhantomRead, btnLostUpdate, btnDeadlock, btnBatchInsert
        );
        TextArea logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(200);
        LogManager.setLogArea(logArea);
        TableView<BatchResult> resultsTableTyped = new TableView<>();
        resultsTableTyped.setPlaceholder(new Label("No results yet"));
        resultsTableTyped.setFixedCellSize(25);
        resultsTableTyped.setPrefHeight(100);
        resultsTableTyped.setMinHeight(100);
        resultsTableTyped.setMaxHeight(200);
        resultsTableTyped.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<BatchResult, Integer> colRun = new TableColumn<>("Run");
        colRun.setCellValueFactory(new PropertyValueFactory<>("run"));
        TableColumn<BatchResult, Long> colAuto = new TableColumn<>("Auto-commit (ms)");
        colAuto.setCellValueFactory(new PropertyValueFactory<>("autoCommitMs"));
        TableColumn<BatchResult, Long> colBatch = new TableColumn<>("Batch commit (ms)");
        colBatch.setCellValueFactory(new PropertyValueFactory<>("batchCommitMs"));
        TableColumn<BatchResult, Long> colSingle = new TableColumn<>("Single Tx Batch (ms)");
        colSingle.setCellValueFactory(new PropertyValueFactory<>("singleTxBatchMs"));
        resultsTableTyped.getColumns().setAll(colRun, colAuto, colBatch, colSingle);
        ObservableList<BatchResult> data = FXCollections.observableArrayList();
        resultsTableTyped.setItems(data);
        final ChartManager chartManager = new ChartManager();
        root.getChildren().addAll(buttonBar, logArea, resultsTableTyped, chartManager.getChart());
        Scene scene = new Scene(root, 900, 600);
        primaryStage.setTitle("Transaction Isolation & Concurrency Demos");
        primaryStage.setScene(scene);
        primaryStage.show();

        btnDirtyRead.setOnAction(e -> {
            try {
                DatabaseManager.resetData();
            } catch (Exception ex) {
                LogManager.log("DB reset error: " + ex.getMessage());
            }
            sgbd.lab2.demo.DirtyReadDemo.run();
        });

        btnNonRepeatableRead.setOnAction(e -> {
            try {
                DatabaseManager.resetData();
            } catch (Exception ex) {
                LogManager.log("DB reset error: " + ex.getMessage());
            }
            sgbd.lab2.demo.NonRepeatableReadDemo.run();
        });

        btnPhantomRead.setOnAction(e -> {
            try {
                DatabaseManager.resetData();
            } catch (Exception ex) {
                LogManager.log("DB reset error: " + ex.getMessage());
            }
            sgbd.lab2.demo.PhantomReadDemo.run();
        });

        btnLostUpdate.setOnAction(e -> {
            try {
                DatabaseManager.resetData();
            } catch (Exception ex) {
                LogManager.log("DB reset error: " + ex.getMessage());
            }
            sgbd.lab2.demo.LostUpdateDemo.run();
        });

        btnDeadlock.setOnAction(e -> {
            try {
                DatabaseManager.resetData();
            } catch (Exception ex) {
                LogManager.log("DB reset error: " + ex.getMessage());
            }
            sgbd.lab2.demo.DeadlockDemo.run();
        });

        btnBatchInsert.setOnAction(e -> {
            data.clear();
            Platform.runLater(chartManager::clear);
            new Thread(() -> {
                int runs = 3;
                int count = 5000;
                long sumAuto = 0, sumBatch = 0, sumSingle = 0;
                for (int i = 1; i <= runs; i++) {
                    try {
                        DatabaseManager.resetData();
                        long t1 = BatchInsertDemo.runAutoCommit(count);
                        DatabaseManager.resetData();
                        long t2 = BatchInsertDemo.runBatchCommit(count, 100);
                        DatabaseManager.resetData();
                        long t3 = BatchInsertDemo.runSingleTransactionBatch(count, 50);
                        BatchResult result = new BatchResult(i, t1, t2, t3);
                        sumAuto += t1;
                        sumBatch += t2;
                        sumSingle += t3;
                        Platform.runLater(() -> data.add(result));
                    } catch (Exception ex) {
                        LogManager.log("Batch run " + i + " error: " + ex.getMessage());
                    }
                }
                long avgAuto = sumAuto / runs;
                long avgBatch = sumBatch / runs;
                long avgSingle = sumSingle / runs;
                Platform.runLater(() -> chartManager.setAverages(avgAuto, avgBatch, avgSingle));
            }).start();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
