package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import jakarta.persistence.PersistenceException;

import static org.junit.jupiter.api.Assertions.*;

public class JpaManagerTest {

    private static final String TEST_PU = "minigit-test-pu"; // test persistence unit name

    @Test
    void theFirstUseOpensTheGivenPersistenceUnit() {
        JpaManager manager = new JpaManager(TEST_PU);
        try {
            assertTrue(manager.getEntityManagerFactory().isOpen());
        } finally {
            manager.close();
        }
    }

    @Test
    void theConstructorDoesNotOpenThePersistenceUnit() {
        // an unknown unit stands for a database that is not running
        JpaManager manager = assertDoesNotThrow(() -> new JpaManager("no-such-pu"));

        assertDoesNotThrow(manager::close);
    }

    @Test
    void anUnknownPersistenceUnitIsRejectedAtTheFirstUse() {
        JpaManager manager = new JpaManager("no-such-pu");

        assertThrows(PersistenceException.class, manager::getEntityManager);
    }

    @Test
    void aPersistenceUnitNameIsRequired() {
        assertThrows(NullPointerException.class, () -> new JpaManager(null));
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
