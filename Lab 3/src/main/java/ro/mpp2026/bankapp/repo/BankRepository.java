package ro.mpp2026.bankapp.repo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import ro.mpp2026.bankapp.model.Bank;
import java.util.List;

public class BankRepository implements IBankRepository {
    private final EntityManagerFactory emf;

    public BankRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public List<Bank> findAll(){
        // try with resources - EntityManager implements AutoCloseable, so it will be closed automatically
        try(EntityManager em=emf.createEntityManager()){
            return em.createQuery("SELECT b FROM Bank b ORDER BY b.id", Bank.class)
                    .getResultList();
        }
    }
}
