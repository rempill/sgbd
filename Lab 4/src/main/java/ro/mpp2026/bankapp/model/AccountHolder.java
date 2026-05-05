package ro.mpp2026.bankapp.model;

import jakarta.persistence.*;

@Entity
@Table(name="account_holders")
public class AccountHolder {
    @EmbeddedId
    private AccountHolderId id=new AccountHolderId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("accountId") // maps the accountId from the embedded id
    @JoinColumn(name="account_id")
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("holderId") // maps the holderId from the embedded id
    @JoinColumn(name="holder_id")
    private Holder holder;

    @Column(name="role_name", nullable = false, length = 40)
    private String roleName="CO_OWNER";

    public AccountHolder() {}

    public AccountHolder(Account account, Holder holder, String roleName) {
        this.account = account;
        this.holder = holder;
        this.roleName = roleName;
    }

    public AccountHolderId getId() {
        return id;
    }
    public void setId(AccountHolderId id) {
        this.id = id;
    }

    public Account getAccount() {
        return account;
    }
    public void setAccount(Account account) {
        this.account = account;
    }

    public Holder getHolder() {
        return holder;
    }
    public void setHolder(Holder holder) {
        this.holder = holder;
    }

    public String getRoleName() {
        return roleName;
    }
    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
}
