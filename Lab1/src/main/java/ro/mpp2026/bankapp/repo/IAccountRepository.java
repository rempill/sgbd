package ro.mpp2026.bankapp.repo;

import ro.mpp2026.bankapp.model.Account;
import ro.mpp2026.bankapp.model.Holder;

import java.sql.SQLException;
import java.util.List;

public interface IAccountRepository {
    List<Account> findByBankId(int bankId) throws SQLException;

    void insert(Account account) throws SQLException;

    void update(Account account) throws SQLException;

    void delete(int id) throws SQLException;

    List<Holder> findHoldersByAccountId(int accountId) throws SQLException;
}
