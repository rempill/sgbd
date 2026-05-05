package ro.mpp2026.bankapp.repo;

import ro.mpp2026.bankapp.model.Bank;

import java.sql.SQLException;
import java.util.List;

public interface IBankRepository {
    List<Bank> findAll() throws SQLException;
}
