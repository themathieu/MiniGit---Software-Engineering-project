package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.ExampleEntity;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.Optional;

/**
 * Demonstrative DAO extending AbstractJpaDao.
 * Shows how to inherit standard CRUD operations and add custom JPQL queries.
 */
public class ExampleDao extends AbstractJpaDao<ExampleEntity, Long> {

    public ExampleDao() {
        super(ExampleEntity.class);
    }

    public ExampleDao(JpaManager jpaManager) {
        super(ExampleEntity.class, jpaManager);
    }

    public Optional<ExampleEntity> findByName(String name) {
        EntityManager em = jpaManager.getEntityManager();
        try {
            ExampleEntity entity = em.createQuery(
                    "SELECT e FROM ExampleEntity e WHERE e.name = :name", ExampleEntity.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return Optional.of(entity);
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }
}
