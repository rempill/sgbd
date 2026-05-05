package ro.mpp2026.bankapp.repo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import ro.mpp2026.bankapp.model.Account;
import ro.mpp2026.bankapp.model.AccountHolder;

import java.util.List;

public class AccountRepository implements IAccountRepository{
    private final EntityManagerFactory emf;

    public AccountRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Account> findByBankId(int bankId) {
        try(EntityManager em=emf.createEntityManager()){
            // jpql navigates through the object graph, so we can use a.bank.id to filter by bankId instead of writing a join
            return em.createQuery("SELECT a FROM Account a WHERE a.bank.id=:bankId ORDER BY a.id", Account.class)
                    .setParameter("bankId", bankId)
                    .getResultList();
        }
    }

    public List<Account> findByBankIdEagerly(int bankId){
        try(EntityManager em=emf.createEntityManager()){
            return em.createQuery("SELECT a FROM Account a JOIN FETCH a.bank WHERE a.bank.id=:bankId ORDER BY a.id",Account.class)
                    .setParameter("bankId", bankId)
                    .getResultList();
        }
    }

    // transactions

    @Override
    public void insert(Account account){
        try(EntityManager em=emf.createEntityManager()){
            em.getTransaction().begin();
            em.persist(account); // persist - makes the entity managed and schedules an insert to the database when the transaction is committed
            em.getTransaction().commit();
        }
    }

    @Override
    public void update(Account account) {
        try(EntityManager em=emf.createEntityManager()){
            em.getTransaction().begin();
            em.merge(account); // merge - copies the state of the given entity onto the existing managed entity with the same id, and returns the managed instance. It schedules an update to the database when the transaction is committed.
            em.getTransaction().commit();
        }
    }

    @Override
    public void delete(int id) {
        try(EntityManager em=emf.createEntityManager()){
            em.getTransaction().begin();
            Account account=em.find(Account.class,id); // find - retrieves an entity by its primary key. It returns a managed entity, so we can delete it directly.
            if(account!=null){
                em.remove(account); // remove - schedules the deletion of the given managed entity from the database when the transaction is committed.
            }
            em.getTransaction().commit();
        }
    }

    // eager loading of holders for an account
    // if we use regular lazy loading, hibernate performs 1 query to get accounts
    // TableView in UI calls account.getBank().getName() for each row
    // meaning we have N+1 problem
    // with eager loading, we fetch the bank together with accounts in a single query, so we avoid the N+1 problem
    @Override
    public List<AccountHolder> findHoldersByAccountId(int accountId) {
        try(EntityManager em=emf.createEntityManager()){
            // generates a single query with a join
            String jpql="SELECT ah FROM AccountHolder ah JOIN FETCH ah.holder WHERE ah.account.id=:accountId";
            return em.createQuery(jpql, AccountHolder.class)
                    .setParameter("accountId", accountId)
                    .getResultList();
        }
    }
}
