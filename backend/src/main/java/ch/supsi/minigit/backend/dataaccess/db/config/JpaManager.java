package ch.supsi.minigit.backend.dataaccess.db.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.Objects;

public class JpaManager {

    private final String persistenceUnitName;

    private EntityManagerFactory entityManagerFactory;

    public JpaManager(String persistenceUnitName) {
        this.persistenceUnitName = Objects.requireNonNull(persistenceUnitName, "persistenceUnitName must not be null");
    }

    public synchronized EntityManagerFactory getEntityManagerFactory() {
        if (entityManagerFactory == null || !entityManagerFactory.isOpen()) {
            entityManagerFactory = Persistence.createEntityManagerFactory(persistenceUnitName);
        }
        return entityManagerFactory;
    }

    public EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public synchronized void close() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }
}
