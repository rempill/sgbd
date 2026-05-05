package ro.mpp2026.bankapp.repo;

import ro.mpp2026.bankapp.model.Account;
import ro.mpp2026.bankapp.model.AccountHolder;
import ro.mpp2026.bankapp.model.Holder;

import java.sql.SQLException;
import java.util.List;

public interface IAccountRepository {
    List<Account> findByBankId(int bankId);

    void insert(Account account);

    void update(Account account);

    void delete(int id);

    List<AccountHolder> findHoldersByAccountId(int accountId);
}
