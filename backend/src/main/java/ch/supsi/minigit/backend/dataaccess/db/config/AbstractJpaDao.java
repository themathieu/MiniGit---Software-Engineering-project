package ch.supsi.minigit.backend.dataaccess.db.config;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Abstract JPA DAO implementation encapsulating common EntityManager operations.
 *
 * @param <T>  Entity type
 * @param <ID> Primary key type
 */
public abstract class AbstractJpaDao<T, ID> implements GenericDao<T, ID> {

    private final Class<T> entityClass;
    protected final JpaManager jpaManager;

    protected AbstractJpaDao(Class<T> entityClass) {
        this.entityClass = entityClass;
        this.jpaManager = JpaManager.getInstance();
    }

    protected AbstractJpaDao(Class<T> entityClass, JpaManager jpaManager) {
        this.entityClass = entityClass;
        this.jpaManager = jpaManager;
    }

    @Override
    public T save(T entity) {
        return jpaManager.executeInTransactionWithResult(em -> em.merge(entity));
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        EntityManager em = jpaManager.getEntityManager();
        try {
            return Optional.ofNullable(em.find(entityClass, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<T> findAll() {
        EntityManager em = jpaManager.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(T entity) {
        jpaManager.executeInTransaction(em -> {
            T managed = em.contains(entity) ? entity : em.merge(entity);
            em.remove(managed);
        });
    }

    @Override
    public void deleteById(ID id) {
        findById(id).ifPresent(this::delete);
    }
}
