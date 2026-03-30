package ro.mpp2026.bankapp.service;

import ro.mpp2026.bankapp.model.Account;
import ro.mpp2026.bankapp.model.Bank;
import ro.mpp2026.bankapp.model.Holder;
import ro.mpp2026.bankapp.repo.IAccountRepository;
import ro.mpp2026.bankapp.repo.IBankRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BankAppService {
    private final IBankRepository bankRepository;
    private final IAccountRepository accountRepository;
    private final List<BankAppObserver> observers = new ArrayList<>();

    public BankAppService(IBankRepository bankRepository, IAccountRepository accountRepository) {
        this.bankRepository = bankRepository;
        this.accountRepository = accountRepository;
    }

    public void addObserver(BankAppObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(BankAppObserver observer) {
        observers.remove(observer);
    }

    public List<Bank> getBanks() throws SQLException {
        return bankRepository.findAll();
    }

    public List<Account> getAccountsForBank(int bankId) throws SQLException {
        return accountRepository.findByBankId(bankId);
    }

    public List<Holder> getHoldersForAccount(int accountId) throws SQLException {
        return accountRepository.findHoldersByAccountId(accountId);
    }

    public void addAccount(Account account) throws SQLException {
        accountRepository.insert(account);
        notifyObservers(DataChangeType.ACCOUNT_ADDED);
    }

    public void updateAccount(Account account) throws SQLException {
        accountRepository.update(account);
        notifyObservers(DataChangeType.ACCOUNT_UPDATED);
    }

    public void deleteAccount(int accountId) throws SQLException {
        accountRepository.delete(accountId);
        notifyObservers(DataChangeType.ACCOUNT_DELETED);
    }

    private void notifyObservers(DataChangeType changeType) {
        for (BankAppObserver observer : List.copyOf(observers)) {
            observer.onDataChanged(changeType);
        }
    }
}
