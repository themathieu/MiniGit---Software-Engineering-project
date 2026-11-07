package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.event.CurrentFileChangedEvent;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.model.operation.DefaultVersionControlOperations;
import ch.supsi.minigit.frontend.model.operation.VersionControlOperations;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VersionControlModelTest {

    // wired as in MainFx, on the real in-memory backend
    private final MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final VersionControlModel model = new VersionControlModel(new DefaultVersionControlOperations(backend), events);
    // the publisher notifies the listeners of the exact class, so every event type must be listed to record all of them
    private final List<ModelEvent> published = recordInOrder(events, RepositoryChangedEvent.class, FilesChangedEvent.class,
            CurrentFileChangedEvent.class, OperationCompletedEvent.class, CommandExecutedEvent.class);

    @Test
    void commitPublishesOnlyTheOutcome() {
        backend.createRepository();
        backend.addFiles("a.txt", "b.txt");

        OperationOutcome outcome = model.commit("first", List.of("a.txt", "b.txt"));

        assertTrue(outcome.success());
        assertEquals("files.committed", outcome.messageKey());
        assertEquals(List.of("a.txt", "b.txt"), outcome.parameters());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), published);
    }

    @Test
    void anEmptyMessageIsRefusedAndTheErrorIsPublished() {
        backend.createRepository();
        backend.addFiles("a.txt");

        OperationOutcome outcome = model.commit("", List.of("a.txt"));

        assertEquals("error.commit.message.blank", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), published);
    }

    @Test
    void anEmptySelectionIsRefusedAndTheErrorIsPublished() {
        backend.createRepository();
        backend.addFiles("a.txt");

        OperationOutcome outcome = model.commit("first", List.of());

        assertEquals("error.commit.files.none", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), published);
    }

    @Test
    void anUnknownFileIsRefusedAndTheErrorIsPublished() {
        backend.createRepository();
        backend.addFiles("a.txt");

        OperationOutcome outcome = model.commit("first", List.of("a.txt", "missing.txt"));

        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("missing.txt"), outcome.parameters());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), published);
    }

    @Test
    void aFileWithNothingToCommitIsRefusedAndTheErrorIsPublished() {
        backend.createRepository();
        backend.addFiles("a.txt");
        model.commit("first", List.of("a.txt"));
        published.clear();

        OperationOutcome outcome = model.commit("second", List.of("a.txt"));

        assertEquals("error.file.nothing.to.commit", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), published);
    }

    @Test
    void withoutARepositoryTheCommitIsRefused() {
        OperationOutcome outcome = model.commit("first", List.of("a.txt"));

        assertEquals("error.repository.none", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), published);
    }

    // mock: checks that the GUI action reaches the operation with the same message and files
    @Test
    void commitPassesTheMessageAndTheFilesToTheOperation() {
        VersionControlOperations operations = mock(VersionControlOperations.class);
        when(operations.commit("first", List.of("a.txt"))).thenReturn(OperationOutcome.success("files.committed", "a.txt"));
        VersionControlModel mockedModel = new VersionControlModel(operations, events);

        mockedModel.commit("first", List.of("a.txt"));

        verify(operations).commit("first", List.of("a.txt"));
        verifyNoMoreInteractions(operations);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        VersionControlOperations operations = mock(VersionControlOperations.class);

        assertThrows(NullPointerException.class, () -> new VersionControlModel(null, events));
        assertThrows(NullPointerException.class, () -> new VersionControlModel(operations, null));
    }
}
