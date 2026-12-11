package ch.supsi.minigit.backend.dataaccess.db.entity;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocumentMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// the mapping of the entities on a real database
class RepositoryEntityPersistenceTest {

    private JpaManager jpa;

    @BeforeEach
    void openTheDatabase() {
        jpa = new JpaManager("minigit-test-pu");
    }

    @AfterEach
    void closeTheDatabase() {
        jpa.close();
    }

    private void persist(Repository repository, String label) {
        EntityManager em = jpa.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(RepositoryEntityMapper.toEntity(repository, label));
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    // a new EntityManager: the repository is read from the database, not from the cache of the one that saved it
    private Repository load(String label) throws DomainException {
        EntityManager em = jpa.getEntityManager();
        try {
            RepositoryEntity entity = em.createQuery("select r from RepositoryEntity r where r.label = :label", RepositoryEntity.class)
                    .setParameter("label", label)
                    .getSingleResult();
            return RepositoryEntityMapper.toRepository(entity);
        } finally {
            em.close();
        }
    }

    @Test
    void aRepositorySavedAndReadAgainIsTheSame() throws DomainException {
        Repository repository = RepositoryEntityMapperTest.sampleRepository();

        persist(repository, "project");

        assertEquals(RepositoryDocumentMapper.toDocument(repository), RepositoryDocumentMapper.toDocument(load("project")));
    }

    @Test
    void twoRepositoriesCannotHaveTheSameLabel() throws DomainException {
        persist(new Repository(), "project");
        Repository other = new Repository();

        assertThrows(RuntimeException.class, () -> persist(other, "project"));
    }

    @Test
    void aLongContentIsSavedWhole() throws DomainException {
        String content = "line\n".repeat(50_000);
        Repository repository = new Repository();
        repository.getCurrentBranch().addFile(TextFile.restore("long.txt", content, null, Instant.EPOCH, null, false, null));

        persist(repository, "long");

        assertEquals(content, load("long").getCurrentBranch().findFile("long.txt").orElseThrow().getContent());
    }

    // the tables of the schema have the names used by the queries and by the documentation
    @Test
    void theTablesHaveTheirNames() throws DomainException {
        persist(RepositoryEntityMapperTest.sampleRepository(), "project");

        EntityManager em = jpa.getEntityManager();
        try {
            for (String table : List.of("repositories", "branches", "branch_files", "commits", "commit_files")) {
                Number rows = (Number) em.createNativeQuery("select count(*) from " + table).getSingleResult();
                assertTrue(rows.longValue() > 0, table);
            }
        } finally {
            em.close();
        }
    }
}