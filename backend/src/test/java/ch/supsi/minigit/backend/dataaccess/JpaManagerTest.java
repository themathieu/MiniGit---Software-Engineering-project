package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JpaManagerTest {

    private static final String TEST_PU = "minigit-test-pu"; // test persistence unit name

    @Test
    void theConstructorOpensTheGivenPersistenceUnit() {
        JpaManager manager = new JpaManager(TEST_PU);
        try {
            assertTrue(manager.getEntityManagerFactory().isOpen());
        } finally {
            manager.close();
        }
    }

    @Test
    void anUnknownPersistenceUnitIsRejected() {
        assertThrows(RuntimeException.class, () -> new JpaManager("no-such-pu"));
    }

    @Test
    void closeClosesTheFactory() {
        JpaManager manager = new JpaManager(TEST_PU);
        EntityManagerFactory factory = manager.getEntityManagerFactory();

        manager.close();

        assertFalse(factory.isOpen());
    }

    @Test
    void eachInstanceHasItsOwnFactory() {
        JpaManager first = new JpaManager(TEST_PU);
        JpaManager second = new JpaManager(TEST_PU);
        try {
            assertNotSame(first.getEntityManagerFactory(), second.getEntityManagerFactory());
        } finally {
            first.close();
            second.close();
        }
    }

    @Test
    void closingOneInstanceDoesNotCloseAnother() {
        JpaManager first = new JpaManager(TEST_PU);
        JpaManager second = new JpaManager(TEST_PU);
        EntityManagerFactory secondFactory = second.getEntityManagerFactory();
        try {
            first.close();

            assertTrue(secondFactory.isOpen());
        } finally {
            second.close();
        }
    }
}
