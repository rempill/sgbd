package ro.mpp2026.bankapp.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name="holders")
public class Holder {
    //(int id, String fullName, String email, String roleName)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="full_name", nullable = false, length = 120)
    private String fullName;

    @Column(unique = true,length=180)
    private String email;

    @OneToMany(mappedBy = "holder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountHolder> accountHolders=new ArrayList<>();

    public Holder() {}

    public Holder(Integer id, String fullName, String email) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public List<AccountHolder> getAccountHolders() {
        return accountHolders;
    }
    public void setAccountHolders(List<AccountHolder> accounts) {
        this.accountHolders = accounts;
    }
}
