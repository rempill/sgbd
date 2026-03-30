package ro.mpp2026.bankapp.model;

import java.math.BigDecimal;

public record Account(int id, int bankId, String iban, String ownerName, BigDecimal balance, String currency) {
}
