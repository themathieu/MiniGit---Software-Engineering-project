package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.DefaultPersistenceService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.InMemoryRepositoryStore;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

// on the real services and the in-memory store
class PersistenceApplicationImplTest {

    private final RepositoryService repositories = new DefaultRepositoryService();
    private final RepositoryStore store = new InMemoryRepositoryStore();
    private final PersistenceApplication application =
            new PersistenceApplicationImpl(repositories, new DefaultPersistenceService(repositories, store));

    @Test
    void saveRepositoryAsSucceedsWithTheLocation() throws DomainException {
        repositories.createRepository();

        OperationOutcome outcome = application.saveRepositoryAs("project.json");

        assertEquals(OperationOutcome.success("repository.saved", "project.json"), outcome);
        assertTrue(store.exists("project.json"));
        assertEquals(Optional.of("project.json"), application.currentRepositoryLocation());
    }

    @Test
    void saveRepositoryAsReportsAnExistingRepository() throws DomainException {
        store.save(new Repository(), "project.json");
        repositories.createRepository();

        OperationOutcome outcome = application.saveRepositoryAs("project.json");

        assertEquals(OperationOutcome.error("error.repository.exists", "project.json"), outcome);
        assertTrue(application.currentRepositoryLocation().isEmpty());
    }

    @Test
    void saveRepositorySucceedsWithTheCurrentLocation() throws DomainException {
        repositories.createRepository();
        application.saveRepositoryAs("project.json");

        OperationOutcome outcome = application.saveRepository();

        assertEquals(OperationOutcome.success("repository.saved", "project.json"), outcome);
    }

    @Test
    void saveRepositoryReportsARepositoryNeverSaved() throws DomainException {
        repositories.createRepository();

        assertEquals(OperationOutcome.error("error.repository.never.saved"), application.saveRepository());
    }

    @Test
    void withoutARepositoryNothingIsSavedAndThereIsNoLocation() {
        assertEquals(OperationOutcome.error("error.repository.none"), application.saveRepositoryAs("project.json"));
        assertEquals(OperationOutcome.error("error.repository.none"), application.saveRepository());
        assertTrue(application.currentRepositoryLocation().isEmpty());
    }

    @Test
    void constructorRefusesNullArguments() {
        DefaultPersistenceService persistence = new DefaultPersistenceService(repositories, store);
        assertThrows(NullPointerException.class, () -> new PersistenceApplicationImpl(null, persistence));
        assertThrows(NullPointerException.class, () -> new PersistenceApplicationImpl(repositories, null));
    }

    @Test
    void saveRepositoryAsReportsABlankLocation() throws DomainException {
        repositories.createRepository();

        assertEquals(OperationOutcome.error("error.repository.location.blank"), application.saveRepositoryAs(" "));
        assertTrue(application.currentRepositoryLocation().isEmpty());
    }

    @Test
    void aNewRepositoryMustBeSavedAsAgain() throws DomainException {
        repositories.createRepository();
        application.saveRepositoryAs("project.json");

        repositories.createRepository();

        assertTrue(application.currentRepositoryLocation().isEmpty());
        assertEquals(OperationOutcome.error("error.repository.never.saved"), application.saveRepository());
    }

    @Test
    void hasUnsavedChangesUntilTheRepositoryIsSaved() throws DomainException {
        repositories.createRepository();
        assertTrue(application.hasUnsavedChanges());

        application.saveRepositoryAs("project.json");

        assertFalse(application.hasUnsavedChanges());
    }

    @Test
    void loadRepositoryMakesItCurrentRemembersLocationAndReturnsSuccessOutcome() throws DomainException {
        Repository saved = new Repository();
        saved.createBranch("dev");
        store.save(saved, "project.json");

        OperationOutcome outcome = application.loadRepository("project.json");

        assertEquals(OperationOutcome.success("repository.loaded", "project.json"), outcome);
        assertSame(saved, repositories.requireCurrentRepository());
        assertEquals(Optional.of("project.json"), application.currentRepositoryLocation());
        assertFalse(application.hasUnsavedChanges());
    }

    @Test
    void loadRepositoryReportsAMissingLocationAndKeepsCurrentState() throws DomainException {
        repositories.createRepository();
        application.saveRepositoryAs("current.json");
        Repository current = repositories.requireCurrentRepository();

        OperationOutcome outcome = application.loadRepository("missing.json");

        assertEquals(OperationOutcome.error("error.repository.not.found", "missing.json"), outcome);
        assertSame(current, repositories.requireCurrentRepository());
        assertEquals(Optional.of("current.json"), application.currentRepositoryLocation());
    }

    @Test
    void loadRepositoryReportsABlankLocation() {
        assertEquals(OperationOutcome.error("error.repository.location.blank"), application.loadRepository(" "));
        assertTrue(application.currentRepositoryLocation().isEmpty());
    }

    @Test
    void checkPersistenceSucceedsWhenTheStoreIsAvailable() {
        assertEquals(OperationOutcome.success(PersistenceApplicationImpl.PERSISTENCE_AVAILABLE_KEY), application.checkPersistence());
    }

    @Test
    void checkPersistenceReportsAnUnavailableStoreWithItsKeyAndParameters() throws DomainException {
        RepositoryStore unavailable = mock(RepositoryStore.class);
        doThrow(new DomainException("error.persistence.filesystem.unavailable", "/home/x/.minigit/repositories"))
                .when(unavailable).checkAvailable();
        PersistenceApplication withoutStore =
                new PersistenceApplicationImpl(repositories, new DefaultPersistenceService(repositories, unavailable));

        assertEquals(OperationOutcome.error("error.persistence.filesystem.unavailable", "/home/x/.minigit/repositories"),
                withoutStore.checkPersistence());
    }
}
