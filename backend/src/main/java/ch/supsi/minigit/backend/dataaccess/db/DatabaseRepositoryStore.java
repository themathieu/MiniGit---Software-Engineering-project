package ch.supsi.minigit.backend.dataaccess.db;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.entity.RepositoryEntity;
import ch.supsi.minigit.backend.dataaccess.db.entity.RepositoryEntityMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;

import java.util.Objects;
import java.util.Optional;

// A repository store on a relational database
public class DatabaseRepositoryStore implements RepositoryStore {

    private static final String BY_LABEL = "select r from RepositoryEntity r where r.label = :label";
    private static final String COUNT_BY_LABEL = "select count(r) from RepositoryEntity r where r.label = :label";

    private final JpaManager jpa;

    public DatabaseRepositoryStore(JpaManager jpa) {
        this.jpa = Objects.requireNonNull(jpa, "jpa must not be null");
    }

    // the old repository with this label is deleted, then the new one is inserted
    @Override
    public void save(Repository repository, String label) throws DomainException {
        RepositoryEntity entity = RepositoryEntityMapper.toEntity(repository, label);

        withEntityManager(label, em -> {
            EntityTransaction transaction = em.getTransaction();
            transaction.begin();
            Optional<RepositoryEntity> old = find(em, label);

            if (old.isPresent()) {
                em.remove(old.get());

                // the delete must reach the database before the insert
                em.flush();
            }

            em.persist(entity);
            transaction.commit();
            return null;
        });
    }

    // the entity is converted while the EntityManager is open
    @Override
    public Repository load(String label) throws DomainException {
        return withEntityManager(label, em -> {
            RepositoryEntity entity = find(em, label).orElseThrow(() -> new DomainException(NOT_FOUND_KEY, label));
            return RepositoryEntityMapper.toRepository(entity);
        });
    }

    @Override
    public boolean exists(String label) throws DomainException {
        return withEntityManager(label, em -> em.createQuery(COUNT_BY_LABEL, Long.class)
                .setParameter("label", label)
                .getSingleResult() > 0);
    }

    private static Optional<RepositoryEntity> find(EntityManager em, String label) {
        return em.createQuery(BY_LABEL, RepositoryEntity.class)
                .setParameter("label", label)
                .getResultList()
                .stream()
                .findFirst();
    }

    // one place: opens EntityManager, runs the work, rolls back what was not committed and close it
    private <R> R withEntityManager(String label, Work<R> work) throws DomainException {
        Objects.requireNonNull(label, "label must not be null");
        EntityManager em = null;
        try {
            em = jpa.getEntityManager();
            return work.runWith(em);
        } catch (PersistenceException e) {
            throw new DomainException(STORE_FAILED_KEY, label);
        } finally {
            close(em);
        }
    }

    private static void close(EntityManager em) {
        if (em == null) {
            return;
        }
        try {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            em.close();
        }
    }

    @FunctionalInterface
    private interface Work<R> {
        R runWith(EntityManager em) throws DomainException;
    }
}
