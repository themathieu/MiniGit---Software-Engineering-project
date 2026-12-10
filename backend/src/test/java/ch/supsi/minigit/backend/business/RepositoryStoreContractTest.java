package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Contract of every RepositoryStore: each implementation extends this class and provides a fresh, empty store. */
public abstract class RepositoryStoreContractTest {

    protected abstract RepositoryStore createStore();

    @Test
    void aStoreReadyToUseIsAvailable() {
        assertDoesNotThrow(() -> createStore().checkAvailable());
    }

    @Test
    void nothingExistsInAnEmptyStore() throws DomainException {
        assertFalse(createStore().exists("project"));
    }

    @Test
    void aSavedRepositoryExistsAtItsLocationOnly() throws DomainException {
        RepositoryStore store = createStore();

        store.save(new Repository(), "project");

        assertTrue(store.exists("project"));
        assertFalse(store.exists("other"));
    }

    @Test
    void loadReturnsTheRepositorySavedAtTheLocation() throws DomainException {
        RepositoryStore store = createStore();
        Repository repository = new Repository();
        repository.createBranch("dev");
        store.save(repository, "project");

        Repository loaded = store.load("project");

        assertEquals(repository.getBranches(), loaded.getBranches());
        assertEquals("dev", loaded.getCurrentBranch().getName());
    }

    @Test
    void loadKeepsTheRepositoriesOfDifferentLocationsApart() throws DomainException {
        RepositoryStore store = createStore();
        Repository withDev = new Repository();
        withDev.createBranch("dev");
        store.save(withDev, "first");
        store.save(new Repository(), "second");

        assertEquals(2, store.load("first").getBranches().size());
        assertEquals(1, store.load("second").getBranches().size());
    }

    @Test
    void saveReplacesTheRepositoryAlreadySavedAtTheLocation() throws DomainException {
        RepositoryStore store = createStore();
        store.save(new Repository(), "project");
        Repository replacement = new Repository();
        replacement.createBranch("dev");

        store.save(replacement, "project");

        assertEquals("dev", store.load("project").getCurrentBranch().getName());
    }

    @Test
    void loadFailsWhenNothingIsSavedAtTheLocation() {
        RepositoryStore store = createStore();

        DomainException e = assertThrows(DomainException.class, () -> store.load("missing"));

        assertEquals(RepositoryStore.NOT_FOUND_KEY, e.getMessageKey());
        assertEquals(List.of("missing"), e.getParameters());
    }
}