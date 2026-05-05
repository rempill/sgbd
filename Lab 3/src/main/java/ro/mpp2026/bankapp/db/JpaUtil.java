package ro.mpp2026.bankapp.db;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.hibernate.engine.config.spi.ConfigurationService;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.service.ServiceRegistry;

import java.util.Map;

public final class JpaUtil {

    private static final EntityManagerFactory entityManagerFactory = buildEntityManagerFactory();

    private static EntityManagerFactory buildEntityManagerFactory() {
        try {
            return Persistence.createEntityManagerFactory("BankAppPU");
        } catch (Throwable ex) {
            System.err.println("Initial EntityManagerFactory creation failed: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }

    public static Map<String,Object> getJpaProperties() {
        // unwrap the EntityManagerFactory to get access to Hibernate's ConfigurationService
        SessionFactoryImplementor sessionFactory=entityManagerFactory.unwrap(SessionFactoryImplementor.class);

        // access internal ServiceRegistry to get the ConfigurationService
        ServiceRegistry serviceRegistry=sessionFactory.getServiceRegistry();

        // pull configservice which holds xml values
        ConfigurationService configService =serviceRegistry.getService(ConfigurationService.class);

        return configService.getSettings();
    }

    public static void shutdown() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }
}