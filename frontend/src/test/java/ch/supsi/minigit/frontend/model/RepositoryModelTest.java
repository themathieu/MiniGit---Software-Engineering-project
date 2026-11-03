package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.EventRecorder.record;
import static ch.supsi.minigit.frontend.model.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepositoryModelTest {

    private final ModelEventPublisher events = new ModelEventPublisher();

    private RepositoryModel modelWith(MiniGitApplication backend) {
        return new RepositoryModel(backend, new RepositoryStatePublisher(backend, events), events);
    }

    private RepositoryModel modelWithRealBackend() {
        return modelWith(new MiniGitApplicationImpl(new DefaultRepositoryService()));
    }

    @Test
    void createRepositoryPublishesTheActiveRepositoryAndTheOutcome() {
        RepositoryModel model = modelWithRealBackend();
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = model.createRepository();

        assertTrue(outcome.success());
        assertEquals("repository.created", outcome.messageKey());
        assertEquals(List.of(new RepositoryChangedEvent(true, "main")), repositories);
        assertEquals(List.of(new OperationCompletedEvent(outcome)), outcomes);
    }

    @Test
    void createRepositoryPublishesTheEmptyFileListOfTheNewRepository() {
        RepositoryModel model = modelWithRealBackend();
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        model.createRepository();

        assertEquals(List.of(new FilesChangedEvent(List.of())), files);
    }

    @Test
    void theOutcomeIsPublishedAfterTheNewState() {
        RepositoryModel model = modelWithRealBackend();
        List<ModelEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = model.createRepository();

        assertEquals(List.of(
                new RepositoryChangedEvent(true, "main"),
                new FilesChangedEvent(List.of()),
                new OperationCompletedEvent(outcome)), published);
    }

    // mock: a backend that refuses the creation is hard to reproduce with the real one
    @Test
    void aFailedCreationPublishesTheErrorAndNoActiveRepository() {
        OperationOutcome error = OperationOutcome.error("error.name.invalid", "main");
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.createRepository()).thenReturn(error);
        RepositoryModel model = modelWith(backend);
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = model.createRepository();

        assertSame(error, outcome);
        assertEquals(List.of(new RepositoryChangedEvent(false, "")), repositories);
        assertEquals(List.of(new OperationCompletedEvent(error)), outcomes);
    }

    @Test
    void saveIsNotImplementedYetAndDoesNotUseTheBackend() {
        MiniGitApplication backend = mock(MiniGitApplication.class);
        RepositoryModel model = modelWith(backend);

        assertFalse(model.save());
        verifyNoInteractions(backend);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        MiniGitApplication backend = mock(MiniGitApplication.class);
        RepositoryStatePublisher state = new RepositoryStatePublisher(backend, events);

        assertThrows(NullPointerException.class, () -> new RepositoryModel(null, state, events));
        assertThrows(NullPointerException.class, () -> new RepositoryModel(backend, null, events));
        assertThrows(NullPointerException.class, () -> new RepositoryModel(backend, state, null));
    }
}