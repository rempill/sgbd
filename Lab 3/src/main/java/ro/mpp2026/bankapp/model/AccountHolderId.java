package ro.mpp2026.bankapp.model;

import java.io.Serializable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class AccountHolderId implements Serializable {
    @Column(name="account_id")
    private Integer accountId;

    @Column(name="holder_id")
    private Integer holderId;

    public AccountHolderId() {}

    public AccountHolderId(Integer accountId, Integer holderId) {
        this.accountId = accountId;
        this.holderId = holderId;
    }

    public Integer getAccountId() {
        return accountId;
    }
    public void setAccountId(Integer accountId) {
        this.accountId = accountId;
    }

    public Integer getHolderId() {
        return holderId;
    }
    public void setHolderId(Integer holderId) {
        this.holderId = holderId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AccountHolderId that = (AccountHolderId) o;
        return Objects.equals(accountId, that.accountId) && Objects.equals(holderId, that.holderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountId, holderId);
    }
}
