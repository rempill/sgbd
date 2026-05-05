package ro.mpp2026.bankapp;

import javafx.application.Application;
import ro.mpp2026.bankapp.ui.BankAppFrame;

public class Main {
    public static void main(String[] args) {
        // Let Hibernate read DB connection settings from hibernate.cfg.xml on the classpath.
        // Launch the JavaFX application, forwarding any provided command-line arguments.
        Application.launch(BankAppFrame.class, args);
    }
}
