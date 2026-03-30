package ro.mpp2026.bankapp.service;

public interface BankAppObserver {
    void onDataChanged(DataChangeType changeType);
}
