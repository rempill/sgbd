package ro.mpp2026.bankapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Many to 1 relationship with Bank
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="bank_id", nullable=false)
    private Bank bank;

    @Column(nullable = false,unique = true,length=34)
    private String iban;

    @Column(name="owner_name", nullable=false,length=120)
    private String ownerName;

    @Column(nullable=false, precision=18, scale=2)
    private BigDecimal balance=BigDecimal.ZERO;

    @Column(nullable=false, length=3)
    private String currency;

    @OneToMany(mappedBy="account",cascade=CascadeType.ALL, orphanRemoval = true)
    private List<AccountHolder> accountHolders=new ArrayList<>();

    public Account(){}
    public Account(Bank bank, String iban, String ownerName, BigDecimal balance, String currency) {
        this.bank = bank;
        this.iban = iban;
        this.ownerName = ownerName;
        this.balance = balance;
        this.currency = currency;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public Bank getBank() {
        return bank;
    }
    public void setBank(Bank bank) {
        this.bank = bank;
    }

    public String getIban() {
        return iban;
    }
    public void setIban(String iban) {
        this.iban = iban;
    }

    public String getOwnerName() {
        return ownerName;
    }
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public List<AccountHolder> getAccountHolders() {
        return accountHolders;
    }
    public void setAccountHolders(List<AccountHolder> accountHolders) {
        this.accountHolders = accountHolders;
    }
}
