package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DefaultPersistenceServiceTest {

    private final RepositoryService repositories = new DefaultRepositoryService();
    private final RepositoryStore store = new InMemoryRepositoryStore();
    private final PersistenceService service = new DefaultPersistenceService(repositories, store);

    @Test
    void saveAsSavesTheCurrentRepositoryAndRemembersTheLocation() throws DomainException {
        repositories.createRepository();
        repositories.requireCurrentRepository().createBranch("dev");

        service.saveAs("project.json");

        assertEquals("dev", store.load("project.json").getCurrentBranch().getName());
        assertEquals(Optional.of("project.json"), repositories.getCurrentLocation());
    }

    @Test
    void saveAsNeverOverwritesAnExistingRepository() throws DomainException {
        Repository other = new Repository();
        store.save(other, "project.json");
        repositories.createRepository();
        repositories.requireCurrentRepository().createBranch("dev");

        DomainException e = assertThrows(DomainException.class, () -> service.saveAs("project.json"));

        assertEquals(PersistenceService.ALREADY_EXISTS_KEY, e.getMessageKey());
        assertEquals(List.of("project.json"), e.getParameters());
        assertSame(other, store.load("project.json"));
        assertTrue(repositories.getCurrentLocation().isEmpty());
    }

    @Test
    void saveAsRefusesTheLocationWhereTheRepositoryIsAlreadySaved() throws DomainException {
        repositories.createRepository();
        service.saveAs("project.json");

        DomainException e = assertThrows(DomainException.class, () -> service.saveAs("project.json"));

        assertEquals(PersistenceService.ALREADY_EXISTS_KEY, e.getMessageKey());
        assertEquals(List.of("project.json"), e.getParameters());
    }

    @Test
    void saveAsRefusesABlankLocation() throws DomainException {
        repositories.createRepository();

        for (String location : new String[]{null, "", "   "}) {
            DomainException e = assertThrows(DomainException.class, () -> service.saveAs(location));

            assertEquals(PersistenceService.LOCATION_BLANK_KEY, e.getMessageKey());
            assertEquals(List.of(), e.getParameters());
        }
        assertTrue(repositories.getCurrentLocation().isEmpty());
    }

    @Test
    void saveAsIsRefusedWithoutAnActiveRepository() throws DomainException {
        DomainException e = assertThrows(DomainException.class, () -> service.saveAs("project.json"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
        assertFalse(store.exists("project.json"));
    }

    @Test
    void aFailedSaveAsDoesNotRememberTheLocation() throws DomainException {
        RepositoryStore failing = mock(RepositoryStore.class);
        doThrow(new DomainException(RepositoryStore.STORE_FAILED_KEY, "project.json"))
                .when(failing).save(any(Repository.class), anyString());
        PersistenceService failingService = new DefaultPersistenceService(repositories, failing);
        repositories.createRepository();

        DomainException e = assertThrows(DomainException.class, () -> failingService.saveAs("project.json"));

        assertEquals(RepositoryStore.STORE_FAILED_KEY, e.getMessageKey());
        assertEquals(List.of("project.json"), e.getParameters());
        assertTrue(repositories.getCurrentLocation().isEmpty());
    }

    @Test
    void saveWritesTheCurrentRepositoryAgainAtItsLocation() throws DomainException {
        repositories.createRepository();
        service.saveAs("project.json");
        repositories.requireCurrentRepository().createBranch("dev");

        service.save();

        assertEquals("dev", store.load("project.json").getCurrentBranch().getName());
        assertEquals(Optional.of("project.json"), repositories.getCurrentLocation());
    }

    @Test
    void saveIsRefusedForARepositoryNeverSaved() throws DomainException {
        repositories.createRepository();

        DomainException e = assertThrows(DomainException.class, service::save);

        assertEquals(PersistenceService.NEVER_SAVED_KEY, e.getMessageKey());
        assertEquals(List.of(), e.getParameters());
    }

    @Test
    void aNewRepositoryMustBeSavedAsAgain() throws DomainException {
        repositories.createRepository();
        service.saveAs("project.json");

        repositories.createRepository();

        DomainException e = assertThrows(DomainException.class, service::save);
        assertEquals(PersistenceService.NEVER_SAVED_KEY, e.getMessageKey());
    }

    @Test
    void saveIsRefusedWithoutAnActiveRepository() {
        DomainException e = assertThrows(DomainException.class, service::save);

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void constructorRefusesNullArguments() {
        assertThrows(NullPointerException.class, () -> new DefaultPersistenceService(null, store));
        assertThrows(NullPointerException.class, () -> new DefaultPersistenceService(repositories, null));
    }

    @Test
    void savingClearsTheUnsavedChanges() throws DomainException {
        repositories.createRepository();

        service.saveAs("project.json");
        assertFalse(repositories.hasUnsavedChanges());

        repositories.requireCurrentRepository().createBranch("dev");
        repositories.markChanged();
        service.save();
        assertFalse(repositories.hasUnsavedChanges());
    }

    @Test
    void aRefusedSaveKeepsTheUnsavedChanges() throws DomainException {
        store.save(new Repository(), "project.json");
        repositories.createRepository();

        assertThrows(DomainException.class, () -> service.saveAs("project.json"));

        assertTrue(repositories.hasUnsavedChanges());
    }

    @Test
    void loadMakesTheLoadedRepositoryCurrentAndRemembersItsLocation() throws DomainException {
        Repository saved = new Repository();
        saved.createBranch("dev");
        store.save(saved, "project.json");

        service.load("project.json");

        assertSame(saved, repositories.requireCurrentRepository());
        assertEquals(Optional.of("project.json"), repositories.getCurrentLocation());
        assertFalse(repositories.hasUnsavedChanges());
    }

    @Test
    void loadedRepositoryCanBeModifiedAndSavedBackToItsLocation() throws DomainException {
        Repository saved = new Repository();
        store.save(saved, "project.json");
        service.load("project.json");
        repositories.requireCurrentRepository().createBranch("dev");

        service.save();

        assertEquals("dev", store.load("project.json").getCurrentBranch().getName());
    }

    @Test
    void loadRefusesABlankLocation() {
        for (String location : new String[]{null, "", "   "}) {
            DomainException e = assertThrows(DomainException.class, () -> service.load(location));

            assertEquals(PersistenceService.LOCATION_BLANK_KEY, e.getMessageKey());
            assertEquals(List.of(), e.getParameters());
        }
        assertTrue(repositories.getCurrentRepository().isEmpty());
        assertTrue(repositories.getCurrentLocation().isEmpty());
    }

    @Test
    void aFailedLoadKeepsTheCurrentRepositoryAndLocation() throws DomainException {
        repositories.createRepository();
        service.saveAs("current.json");
        Repository current = repositories.requireCurrentRepository();

        DomainException e = assertThrows(DomainException.class, () -> service.load("missing.json"));

        assertEquals(RepositoryStore.NOT_FOUND_KEY, e.getMessageKey());
        assertEquals(List.of("missing.json"), e.getParameters());
        assertSame(current, repositories.requireCurrentRepository());
        assertEquals(Optional.of("current.json"), repositories.getCurrentLocation());
        assertFalse(repositories.hasUnsavedChanges());
    }

    @Test
    void checkAvailablePassesWhenTheStoreIsAvailable() {
        assertDoesNotThrow(service::checkAvailable);
    }

    @Test
    void checkAvailablePassesOnTheErrorOfTheStore() throws DomainException {
        RepositoryStore unavailable = mock(RepositoryStore.class);
        DomainException error = new DomainException("error.persistence.database.unavailable");
        doThrow(error).when(unavailable).checkAvailable();

        DomainException e = assertThrows(DomainException.class,
                () -> new DefaultPersistenceService(repositories, unavailable).checkAvailable());

        assertSame(error, e);
    }
}
