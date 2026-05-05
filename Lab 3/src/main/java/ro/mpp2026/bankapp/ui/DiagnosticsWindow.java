package ro.mpp2026.bankapp.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import ro.mpp2026.bankapp.service.ConnectionPoolTester;

public class DiagnosticsWindow {

    private final ConnectionPoolTester tester;

    public DiagnosticsWindow() {
        this.tester = new ConnectionPoolTester();
    }

    public void show(){
        Stage stage= new Stage();
        stage.setTitle("Lab 3: Performance Measurements");

        // text area to display the test results
        TextArea consoleOutput = new TextArea();
        consoleOutput.setEditable(false);
        consoleOutput.setPrefHeight(400);
        consoleOutput.setFont(Font.font("Monospaced", 12));

        // Task A Button
        Button btnPerf = new Button("Run Task A: Performance Test");
        btnPerf.setMaxWidth(Double.MAX_VALUE);
        btnPerf.setOnAction(e -> {
            consoleOutput.appendText("Running Performance Test... (Please wait)\n");
            btnPerf.setDisable(true);

            // Run the database task on a background thread to keep the UI responsive
            new Thread(() -> {
                String result = tester.runPerformanceTest();

                // Switch back to the JavaFX Application Thread to update the UI
                Platform.runLater(() -> {
                    consoleOutput.appendText(result + "\n");
                    btnPerf.setDisable(false);
                });
            }).start();
        });

        // Task B Button
        Button btnLeak = new Button("Run Task B: Leak Test");
        btnLeak.setMaxWidth(Double.MAX_VALUE);
        btnLeak.setOnAction(e -> {
            consoleOutput.appendText("Running Leak Test... (Simulating exhaustion...)\n");
            btnLeak.setDisable(true);

            new Thread(() -> {
                String result = tester.runLeakTest();

                Platform.runLater(() -> {
                    consoleOutput.appendText(result + "\n");
                    btnLeak.setDisable(false);
                });
            }).start();
        });

        VBox layout = new VBox(10, btnPerf, btnLeak, consoleOutput);
        layout.setPadding(new Insets(15));

        stage.setScene(new Scene(layout, 600, 500));

        // Ensure the connection pool is closed if the user closes this specific window
        stage.setOnCloseRequest(e -> tester.shutdown());

        stage.show();
    }
}
