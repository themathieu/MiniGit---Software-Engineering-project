package ch.supsi.minigit.frontend.model;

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
import ch.supsi.minigit.frontend.model.operation.DefaultRepositoryOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryStatePublisher;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.last;
import static ch.supsi.minigit.frontend.model.event.EventRecorder.record;
import static ch.supsi.minigit.frontend.model.event.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepositoryModelTest {

    private final ModelEventPublisher events = new ModelEventPublisher();

    // wired as in MainFx, on the real in-memory backend
    private RepositoryModel modelWithRealBackend() {
        RepositoryService repositoryService = new DefaultRepositoryService();
        MiniGitApplication backend = new MiniGitApplicationImpl(repositoryService,
                new DefaultFileService(repositoryService), new DefaultVersionControlService(repositoryService),
                mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
        RepositoryOperations operations = new DefaultRepositoryOperations(backend, mock(PersistenceApplication.class),
                new RepositoryStatePublisher(backend, events));
        return new RepositoryModel(operations, events);
    }

    private RepositoryModel modelWithPersistence() {
        Backend backend = TestBackends.withDefaultPreferences();
        RepositoryOperations operations = new DefaultRepositoryOperations(backend.miniGit(), backend.persistence(),
                new RepositoryStatePublisher(backend.miniGit(), events));
        return new RepositoryModel(operations, events);
    }

    @Test
    void createRepositoryPublishesTheNewStateThenTheOutcome() {
        RepositoryModel model = modelWithRealBackend();
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(model::createRepository);

        assertTrue(outcome.success());
        assertEquals(List.of(
                new RepositoryChangedEvent(SOURCE, true, "main"),
                new FilesChangedEvent(SOURCE, List.of()),
                new OperationCompletedEvent(SOURCE, outcome)), published);
    }

    // mock of the operations: the model only has to report what the operation returned
    @Test
    void aFailedCreationReportsTheError() {
        OperationOutcome error = OperationOutcome.error("error.name.invalid", "main");
        RepositoryOperations operations = mock(RepositoryOperations.class);
        when(operations.createRepository()).thenReturn(error);
        RepositoryModel model = new RepositoryModel(operations, events);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        assertSame(error, outcomeOf(model::createRepository));
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, error)), outcomes);
    }

    @Test
    void saveRepositoryAsReportsOnlyTheOutcome() {
        RepositoryModel model = modelWithPersistence();
        model.createRepository();
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.saveRepositoryAs("project"));

        assertTrue(outcome.success());
        assertEquals("repository.saved", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, outcome)), published);
        assertTrue(model.hasSaveLocation());
    }

    @Test
    void saveRepositoryReportsItsOutcomeTheRefusalToo() {
        RepositoryModel model = modelWithPersistence();
        model.createRepository();
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(model::saveRepository);

        assertEquals("error.repository.never.saved", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, outcome)), outcomes);
        assertFalse(model.hasSaveLocation());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        RepositoryOperations operations = mock(RepositoryOperations.class);

        assertThrows(NullPointerException.class, () -> new RepositoryModel(null, events));
        assertThrows(NullPointerException.class, () -> new RepositoryModel(operations, null));
    }

    @Test
    void createBranchPublishesTheNewStateThenTheOutcome() {
        RepositoryModel model = modelWithRealBackend();
        model.createRepository();
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.createBranch("dev"));

        assertTrue(outcome.success());
        assertEquals(List.of(
                new RepositoryChangedEvent(SOURCE, true, "dev"),
                new FilesChangedEvent(SOURCE, List.of()),
                new OperationCompletedEvent(SOURCE, outcome)), published);
    }

    @Test
    void aRefusedBranchCreationReportsOnlyTheError() {
        RepositoryModel model = modelWithRealBackend();
        model.createRepository();
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.createBranch(""));

        assertFalse(outcome.success());
        assertEquals("error.name.blank", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, outcome)), published);
    }

    @Test
    void theUnsavedChangesAreThoseOfTheRepository() {
        RepositoryOperations operations = mock(RepositoryOperations.class);
        when(operations.hasUnsavedChanges()).thenReturn(true);

        assertTrue(new RepositoryModel(operations, events).hasUnsavedChanges());
    }

    @Test
    void openRepositoryPublishesTheNewStateThenTheOutcome() {
        Backend backend = TestBackends.withDefaultPreferences();
        RepositoryOperations operations = new DefaultRepositoryOperations(backend.miniGit(), backend.persistence(),
                new RepositoryStatePublisher(backend.miniGit(), events));
        RepositoryModel model = new RepositoryModel(operations, events);
        model.createRepository();
        model.createBranch("dev");
        model.saveRepositoryAs("project");
        model.createRepository();

        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.openRepository("project"));

        assertTrue(outcome.success());
        assertEquals("repository.loaded", outcome.messageKey());
        assertEquals(List.of(
                new RepositoryChangedEvent(SOURCE, true, "dev"),
                new FilesChangedEvent(SOURCE, List.of()),
                new OperationCompletedEvent(SOURCE, outcome)), published);
    }

    @Test
    void aFailedOpenReportsOnlyTheOutcome() {
        RepositoryModel model = modelWithPersistence();
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.openRepository("missing"));

        assertFalse(outcome.success());
        assertEquals("error.repository.not.found", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, outcome)), published);
    }

    private OperationOutcome outcomeOf(Runnable action) {
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        action.run();
        return last(outcomes).outcome();
    }
}
