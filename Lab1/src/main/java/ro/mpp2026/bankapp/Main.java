package ro.mpp2026.bankapp;

import javafx.application.Application;
import ro.mpp2026.bankapp.config.DotEnv;
import ro.mpp2026.bankapp.ui.BankAppFrame;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Map<String, String> dotEnv = DotEnv.load(".env");

        String url = DotEnv.get(dotEnv, "DB_URL", "jdbc:postgresql://localhost:5432/bankapp");
        String user = DotEnv.get(dotEnv, "DB_USER", "");
        String password = DotEnv.get(dotEnv, "DB_PASS", "");

        Application.launch(
                BankAppFrame.class,
                "--db.url=" + url,
                "--db.user=" + user,
                "--db.pass=" + password
        );
    }
}
