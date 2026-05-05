// This file is excluded from compilation by Gradle. See build.gradle for exclusion rules.

package ro.mpp2026.bankapp.oldrepo;

import ro.mpp2026.bankapp.db.DatabaseManager;
import ro.mpp2026.bankapp.model.Account;
import ro.mpp2026.bankapp.model.Holder;
import ro.mpp2026.bankapp.repo.IAccountRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository implements IAccountRepository {
    private final DatabaseManager databaseManager;

    public AccountRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public List<Account> findByBankId(int bankId) throws SQLException {
        String sql = "SELECT id, bank_id, iban, owner_name, balance, currency FROM accounts WHERE bank_id = ? ORDER BY id";
        List<Account> result = new ArrayList<>();

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bankId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.add(mapAccount(rs));
                }
            }
        }

        return result;
    }

    public void insert(Account account) throws SQLException {
        String sql = "INSERT INTO accounts(bank_id, iban, owner_name, balance, currency) VALUES(?, ?, ?, ?, ?)";

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatement(statement, account);
            statement.executeUpdate();
        }
    }

    public void update(Account account) throws SQLException {
        String sql = "UPDATE accounts SET bank_id = ?, iban = ?, owner_name = ?, balance = ?, currency = ? WHERE id = ?";

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatement(statement, account);
            statement.setInt(6, account.id());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM accounts WHERE id = ?";

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    public List<Holder> findHoldersByAccountId(int accountId) throws SQLException {
        String sql = """
                SELECT h.id, h.full_name, h.email, ah.role_name
                FROM holders h
                JOIN account_holders ah ON ah.holder_id = h.id
                WHERE ah.account_id = ?
                ORDER BY h.id
                """;
        List<Holder> result = new ArrayList<>();

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.add(new Holder(
                            rs.getInt("id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("role_name")
                    ));
                }
            }
        }

        return result;
    }

    private Account mapAccount(ResultSet rs) throws SQLException {
        return new Account(
                rs.getInt("id"),
                rs.getInt("bank_id"),
                rs.getString("iban"),
                rs.getString("owner_name"),
                rs.getBigDecimal("balance"),
                rs.getString("currency")
        );
    }

    private void fillStatement(PreparedStatement statement, Account account) throws SQLException {
        statement.setInt(1, account.bankId());
        statement.setString(2, account.iban());
        statement.setString(3, account.ownerName());
        if (account.balance() == null) {
            statement.setNull(4, Types.DECIMAL);
        } else {
            statement.setBigDecimal(4, account.balance());
        }
        statement.setString(5, account.currency());
    }
}
