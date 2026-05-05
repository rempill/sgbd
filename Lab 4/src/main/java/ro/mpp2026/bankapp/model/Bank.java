package ro.mpp2026.bankapp.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name="banks")
public class Bank {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable=false,unique=true,length=120)
    private String name;

    // 1 to N relationship with Account
    // lazy fetching: accounts are loaded only when accessed
    @OneToMany(mappedBy="bank", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
    private List<Account> accounts=new ArrayList<>();

    public Bank(){}

    public Bank(String name) {
        this.name = name;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public List<Account> getAccounts() {
        return accounts;
    }
    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }
}
