package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Repository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DefaultRepositoryServiceTest {

    @Test
    void thereIsNoCurrentRepositoryBeforeTheFirstCreation() {
        RepositoryService service = new DefaultRepositoryService();

        assertTrue(service.getCurrentRepository().isEmpty());
    }

    @Test
    void createRepositoryMakesItTheCurrentOneWithMainAsCurrentBranch() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();

        service.createRepository();

        Repository current = service.getCurrentRepository().orElseThrow();
        assertEquals(List.of(new Branch("main")), current.getBranches());
        assertEquals(new Branch("main"), current.getCurrentBranch());
    }

    @Test
    void createRepositoryReplacesThePreviousOne() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository();
        Repository first = service.getCurrentRepository().orElseThrow();

        service.createRepository();

        assertNotSame(first, service.getCurrentRepository().orElseThrow());
    }

    @Test
    void requireCurrentRepositoryRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, service::requireCurrentRepository);

        assertEquals("error.repository.none", e.getMessageKey());
        assertEquals(List.of(), e.getParameters());
    }

    @Test
    void requireCurrentRepositoryReturnsTheActiveRepository() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository();

        assertSame(service.getCurrentRepository().orElseThrow(), service.requireCurrentRepository());
    }

    @Test
    void aNewRepositoryHasNoLocation() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository();

        assertTrue(service.getCurrentLocation().isEmpty());
    }

    @Test
    void rememberLocationMakesItTheLocationOfTheCurrentRepository() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository();

        service.rememberLocation("project.json");

        assertEquals("project.json", service.getCurrentLocation().orElseThrow());
    }

    @Test
    void createRepositoryForgetsTheLocationOfThePreviousOne() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository();
        service.rememberLocation("project.json");

        service.createRepository();

        assertTrue(service.getCurrentLocation().isEmpty());
    }

    @Test
    void rememberLocationIsRefusedWithoutAnActiveRepository() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.rememberLocation("project.json"));

        assertEquals("error.repository.none", e.getMessageKey());
        assertEquals(List.of(), e.getParameters());
        assertTrue(service.getCurrentLocation().isEmpty());
    }


    @Test
    void withoutARepositoryThereIsNothingToSave() {
        RepositoryService service = new DefaultRepositoryService();
        service.markChanged();

        assertFalse(service.hasUnsavedChanges());
    }

    @Test
    void aNewRepositoryHasUnsavedChangesUntilItIsSaved() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();

        service.createRepository();
        assertTrue(service.hasUnsavedChanges());

        service.markSaved();
        assertFalse(service.hasUnsavedChanges());

        service.markChanged();
        assertTrue(service.hasUnsavedChanges());
    }

    @Test
    void openRepositoryReplacesTheCurrentOneRemembersLocationAndClearsUnsavedChanges() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository();
        Repository loaded = new Repository();
        loaded.createBranch("dev");

        service.openRepository(loaded, "project.json");

        assertSame(loaded, service.requireCurrentRepository());
        assertEquals(Optional.of("project.json"), service.getCurrentLocation());
        assertFalse(service.hasUnsavedChanges());
    }

    @Test
    void openRepositoryRejectsNullArguments() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        Repository repository = new Repository();

        assertThrows(NullPointerException.class, () -> service.openRepository(null, "project.json"));
        assertThrows(NullPointerException.class, () -> service.openRepository(repository, null));
    }
}
