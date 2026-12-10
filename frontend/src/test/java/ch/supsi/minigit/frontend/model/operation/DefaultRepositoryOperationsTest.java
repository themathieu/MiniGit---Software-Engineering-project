package ch.supsi.minigit.frontend.model.operation;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import ch.supsi.minigit.backend.application.PersistenceApplication;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.frontend.di.TestBackends;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.AbstractEvent;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DefaultRepositoryOperationsTest {

    private final ModelEventPublisher events = new ModelEventPublisher();

    private static MiniGitApplication realBackend() {
        RepositoryService repositoryService = new DefaultRepositoryService();
        return new MiniGitApplicationImpl(repositoryService,
                new DefaultFileService(repositoryService), new DefaultVersionControlService(repositoryService),
                mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    }

    private RepositoryOperations operationsWith(MiniGitApplication backend) {
        return new DefaultRepositoryOperations(backend, mock(PersistenceApplication.class),
                new RepositoryStatePublisher(backend, events));
    }

    private RepositoryOperations operationsOn(Backend backend) {
        return new DefaultRepositoryOperations(backend.miniGit(), backend.persistence(),
                new RepositoryStatePublisher(backend.miniGit(), events));
    }

    @Test
    void createRepositoryPublishesTheNewStateAndReturnsTheOutcome() {
        RepositoryOperations operations = operationsWith(realBackend());
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = operations.createRepository();

        assertTrue(outcome.success());
        assertEquals("repository.created", outcome.messageKey());
        assertEquals(List.of(new RepositoryChangedEvent(SOURCE, true, "main"), new FilesChangedEvent(SOURCE, List.of())), published);
    }

    // mock: a backend that refuses the creation is hard to reproduce with the real one
    @Test
    void aFailedCreationPublishesNothing() {
        OperationOutcome error = OperationOutcome.error("error.name.invalid", "main");
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.createRepository()).thenReturn(error);
        RepositoryOperations operations = operationsWith(backend);
        List<AbstractEvent> published = recordInOrder(events, RepositoryChangedEvent.class, FilesChangedEvent.class);

        assertSame(error, operations.createRepository());
        assertTrue(published.isEmpty());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        MiniGitApplication backend = mock(MiniGitApplication.class);
        PersistenceApplication persistence = mock(PersistenceApplication.class);
        RepositoryStatePublisher state = new RepositoryStatePublisher(backend, events);

        assertThrows(NullPointerException.class, () -> new DefaultRepositoryOperations(null, persistence, state));
        assertThrows(NullPointerException.class, () -> new DefaultRepositoryOperations(backend, null, state));
        assertThrows(NullPointerException.class, () -> new DefaultRepositoryOperations(backend, persistence, null));
    }

    @Test
    void createBranchPublishesTheNewStateAndReturnsTheOutcome() {
        RepositoryOperations operations = operationsWith(realBackend());
        operations.createRepository();
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = operations.createBranch("dev");

        assertTrue(outcome.success());
        assertEquals("branch.created", outcome.messageKey());
        assertEquals(List.of(new RepositoryChangedEvent(SOURCE, true, "dev"), new FilesChangedEvent(SOURCE, List.of())), published);
    }

    @Test
    void aRefusedBranchCreationPublishesNothing() {
        RepositoryOperations operations = operationsWith(realBackend());
        operations.createRepository();
        List<AbstractEvent> published = recordInOrder(events, RepositoryChangedEvent.class, FilesChangedEvent.class);

        OperationOutcome outcome = operations.createBranch("main");

        assertFalse(outcome.success());
        assertEquals("error.branch.duplicate", outcome.messageKey());
        assertEquals(List.of("main"), outcome.parameters());
        assertTrue(published.isEmpty());
    }

    @Test
    void theUnsavedChangesComeFromThePersistenceFacade() {
        MiniGitApplication backend = mock(MiniGitApplication.class);
        PersistenceApplication persistence = mock(PersistenceApplication.class);
        when(persistence.hasUnsavedChanges()).thenReturn(true);

        RepositoryOperations operations = new DefaultRepositoryOperations(backend, persistence,
                new RepositoryStatePublisher(backend, events));

        assertTrue(operations.hasUnsavedChanges());
    }

    @Test
    void saveRepositoryAsSavesAtTheLocationAndPublishesNothing() {
        RepositoryOperations operations = operationsOn(TestBackends.withDefaultPreferences());
        operations.createRepository();
        List<AbstractEvent> published = recordInOrder(events, RepositoryChangedEvent.class, FilesChangedEvent.class);

        OperationOutcome outcome = operations.saveRepositoryAs("project");

        assertTrue(outcome.success());
        assertEquals("repository.saved", outcome.messageKey());
        assertEquals(List.of("project"), outcome.parameters());
        assertTrue(operations.hasSaveLocation());
        assertTrue(published.isEmpty());
    }

    @Test
    void saveRepositorySavesAgainAtTheLocationOfTheLastSaveAs() {
        RepositoryOperations operations = operationsOn(TestBackends.withDefaultPreferences());
        operations.createRepository();
        operations.saveRepositoryAs("project");

        OperationOutcome outcome = operations.saveRepository();

        assertTrue(outcome.success());
        assertEquals(List.of("project"), outcome.parameters());
    }

    @Test
    void aRepositoryNeverSavedHasNoSaveLocationAndSaveIsRefused() {
        RepositoryOperations operations = operationsOn(TestBackends.withDefaultPreferences());
        operations.createRepository();

        OperationOutcome outcome = operations.saveRepository();

        assertFalse(operations.hasSaveLocation());
        assertFalse(outcome.success());
        assertEquals("error.repository.never.saved", outcome.messageKey());
    }

    @Test
    void saveRepositoryAsRefusesALocationAlreadyUsed() {
        RepositoryOperations operations = operationsOn(TestBackends.withDefaultPreferences());
        operations.createRepository();
        operations.saveRepositoryAs("project");
        operations.createRepository();

        OperationOutcome outcome = operations.saveRepositoryAs("project");

        assertFalse(outcome.success());
        assertEquals("error.repository.exists", outcome.messageKey());
        assertEquals(List.of("project"), outcome.parameters());
    }

    @Test
    void openRepositoryLoadsPublishesTheNewStateAndReturnsTheOutcome() {
        Backend backend = TestBackends.withDefaultPreferences();
        RepositoryOperations operations = operationsOn(backend);
        operations.createRepository();
        operations.createBranch("dev");
        backend.miniGit().addFiles(List.of("a.txt"));
        operations.saveRepositoryAs("project");
        operations.createRepository();

        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = operations.openRepository("project");

        assertTrue(outcome.success());
        assertEquals("repository.loaded", outcome.messageKey());
        assertEquals(List.of("project"), outcome.parameters());
        assertTrue(operations.hasSaveLocation());
        assertFalse(operations.hasUnsavedChanges());
        assertEquals(2, published.size());
        assertEquals(new RepositoryChangedEvent(SOURCE, true, "dev"), published.get(0));
        assertEquals(List.of("a.txt"), ((FilesChangedEvent) published.get(1)).fileNames());
    }

    @Test
    void aFailedOpenPublishesNothing() {
        RepositoryOperations operations = operationsOn(TestBackends.withDefaultPreferences());
        List<AbstractEvent> published = recordInOrder(events, RepositoryChangedEvent.class, FilesChangedEvent.class);

        OperationOutcome outcome = operations.openRepository("missing");

        assertFalse(outcome.success());
        assertEquals("error.repository.not.found", outcome.messageKey());
        assertEquals(List.of("missing"), outcome.parameters());
        assertTrue(published.isEmpty());
    }

    @Test
    void checkPersistenceReturnsTheOutcomeOfThePersistenceFacadeAndPublishesNothing() {
        MiniGitApplication backend = mock(MiniGitApplication.class);
        PersistenceApplication persistence = mock(PersistenceApplication.class);
        OperationOutcome unavailable = OperationOutcome.error("error.persistence.database.unavailable");
        when(persistence.checkPersistence()).thenReturn(unavailable);
        List<AbstractEvent> published = recordInOrder(events, RepositoryChangedEvent.class, FilesChangedEvent.class);

        OperationOutcome outcome = new DefaultRepositoryOperations(backend, persistence,
                new RepositoryStatePublisher(backend, events)).checkPersistence();

        assertSame(unavailable, outcome);
        assertTrue(published.isEmpty());
    }

    @Test
    void theInMemoryStoreOfTheTestBackendIsAvailable() {
        assertTrue(operationsOn(TestBackends.withDefaultPreferences()).checkPersistence().success());
    }
}
