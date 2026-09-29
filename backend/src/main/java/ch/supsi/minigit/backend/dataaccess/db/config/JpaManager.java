package ch.supsi.minigit.backend.dataaccess.db.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.function.Consumer;
import java.util.function.Function;

public class JpaManager {

    private static JpaManager instance;

    private static String persistenceUnitName = "minigit-pu";
    private EntityManagerFactory entityManagerFactory;

    private JpaManager() {
        this.entityManagerFactory = Persistence.createEntityManagerFactory(persistenceUnitName);
    }

    public static synchronized JpaManager getInstance() {
        if (instance == null) {
            instance = new JpaManager();
        }
        return instance;
    }

    /**
     * Allows configuring a different persistence unit name (e.g., for testing).
     * Must be called before the first getInstance() or after close().
     */
    public static synchronized void setPersistenceUnitName(String name) {
        if (instance != null) {
            instance.close();
            instance = null;
        }
        persistenceUnitName = name;
    }

    public EntityManagerFactory getEntityManagerFactory() {
        if (entityManagerFactory == null || !entityManagerFactory.isOpen()) {
            entityManagerFactory = Persistence.createEntityManagerFactory(persistenceUnitName);
        }
        return entityManagerFactory;
    }

    public EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /**
     * Executes an operation within a transaction without returning a result.
     */
    public void executeInTransaction(Consumer<EntityManager> action) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            action.accept(em);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Transaction failed", e);
        } finally {
            em.close();
        }
    }

    /**
     * Executes an operation within a transaction and returns a result.
     */
    public <R> R executeInTransactionWithResult(Function<EntityManager, R> action) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R result = action.apply(em);
            tx.commit();
            return result;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Transaction failed", e);
        } finally {
            em.close();
        }
    }

    public synchronized void close() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
        instance = null;
    }
}
