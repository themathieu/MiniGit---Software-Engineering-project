package ch.supsi.minigit.backend.business.dataaccess;

import ch.supsi.minigit.backend.business.entity.ExampleEntity;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.ExampleDao;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ExampleDaoTest {

    private static JpaManager jpaManager;
    private ExampleDao exampleDao;

    @BeforeAll
    static void setUpAll() {
        JpaManager.setPersistenceUnitName("minigit-test-pu");
        jpaManager = JpaManager.getInstance();
    }

    @AfterAll
    static void tearDownAll() {
        if (jpaManager != null) {
            jpaManager.close();
        }
    }

    @BeforeEach
    void setUp() {
        exampleDao = new ExampleDao(jpaManager);
    }

    @Test
    void testSaveAndFindById() {
        ExampleEntity entity = new ExampleEntity("sample-item", "Test description");
        ExampleEntity saved = exampleDao.save(entity);

        assertNotNull(saved.getId());
        assertEquals("sample-item", saved.getName());
        assertEquals("Test description", saved.getDescription());
        assertNotNull(saved.getCreatedAt());

        Optional<ExampleEntity> found = exampleDao.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("sample-item", found.get().getName());
    }

    @Test
    void testFindByName() {
        ExampleEntity entity = new ExampleEntity("unique-item", "Another description");
        exampleDao.save(entity);

        Optional<ExampleEntity> found = exampleDao.findByName("unique-item");
        assertTrue(found.isPresent());
        assertEquals("Another description", found.get().getDescription());

        Optional<ExampleEntity> notFound = exampleDao.findByName("non-existent");
        assertTrue(notFound.isEmpty());
    }

    @Test
    void testFindAllAndDelete() {
        ExampleEntity e1 = exampleDao.save(new ExampleEntity("item-1", "desc 1"));
        ExampleEntity e2 = exampleDao.save(new ExampleEntity("item-2", "desc 2"));

        List<ExampleEntity> all = exampleDao.findAll();
        assertTrue(all.size() >= 2);

        exampleDao.delete(e1);
        Optional<ExampleEntity> deleted = exampleDao.findById(e1.getId());
        assertTrue(deleted.isEmpty());
    }
}
