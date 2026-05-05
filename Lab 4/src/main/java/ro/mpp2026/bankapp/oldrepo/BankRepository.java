package ro.mpp2026.bankapp.oldrepo;

import ro.mpp2026.bankapp.db.DatabaseManager;
import ro.mpp2026.bankapp.model.Bank;
import ro.mpp2026.bankapp.repo.IBankRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BankRepository implements IBankRepository {
    private final DatabaseManager databaseManager;

    public BankRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public List<Bank> findAll() throws SQLException {
        String sql = "SELECT id, name FROM banks ORDER BY id";
        List<Bank> result = new ArrayList<>();

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                result.add(new Bank(
                        rs.getInt("id"),
                        rs.getString("name")
                ));
            }
        }

        return result;
    }
}
