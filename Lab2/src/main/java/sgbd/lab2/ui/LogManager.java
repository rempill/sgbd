package sgbd.lab2.ui;

import javafx.application.Platform;
import javafx.scene.control.TextArea;

public class LogManager {
    private static TextArea logArea;

    public static void setLogArea(TextArea area) {
        logArea = area;
    }

    public static void log(String message) {
        if (logArea != null) {
            Platform.runLater(() -> logArea.appendText(message + "\n"));
        }
    }

    public static void clear() {
        if (logArea != null) {
            Platform.runLater(() -> logArea.clear());
        }
    }
}
