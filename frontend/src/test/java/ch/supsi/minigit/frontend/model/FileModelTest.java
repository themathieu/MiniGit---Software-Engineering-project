package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.operation.DefaultFileOperations;
import ch.supsi.minigit.frontend.model.operation.FileOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryStatePublisher;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.record;
import static ch.supsi.minigit.frontend.model.event.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FileModelTest {

    // wired as in MainFx, on the real in-memory backend
    private final MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final FileModel model = new FileModel(
            new DefaultFileOperations(backend, new RepositoryStatePublisher(backend, events)), events);

    @Test
    void createNewFilePublishesTheFilesThenTheOutcome() {
        backend.createRepository();
        List<ModelEvent> published = recordInOrder(events, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = model.createNewFile("a.txt");

        assertTrue(outcome.success());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(
                new FilesChangedEvent(List.of("a.txt")),
                new OperationCompletedEvent(outcome)), published);
    }

    @Test
    void aDuplicateFileReportsTheErrorAndChangesNoFile() {
        backend.createRepository();
        model.createNewFile("a.txt");
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = model.createNewFile("a.txt");

        assertEquals("error.file.duplicate", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), outcomes);
        assertTrue(files.isEmpty());
    }

    @Test
    void withoutARepositoryTheFileIsRefused() {
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = model.createNewFile("a.txt");

        assertEquals("error.repository.none", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), outcomes);
    }

    // mock: checks that the GUI action becomes a one-file add
    @Test
    void createNewFileAddsExactlyThatFile() {
        FileOperations operations = mock(FileOperations.class);
        when(operations.addFiles(List.of("a.txt"))).thenReturn(OperationOutcome.success("files.created", "a.txt"));
        FileModel mockedModel = new FileModel(operations, events);

        mockedModel.createNewFile("a.txt");

        verify(operations).addFiles(List.of("a.txt"));
        verifyNoMoreInteractions(operations);
    }

    @Test
    void deleteFilePublishesTheRemainingFilesThenTheOutcome() {
        backend.createRepository();
        model.createNewFile("a.txt");
        model.createNewFile("b.txt");
        List<ModelEvent> published = recordInOrder(events, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = model.deleteFile("a.txt");

        assertTrue(outcome.success());
        assertEquals("files.removed", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(
                new FilesChangedEvent(List.of("b.txt")),
                new OperationCompletedEvent(outcome)), published);
    }

    @Test
    void deletingAnUnknownFileReportsTheErrorAndChangesNoFile() {
        backend.createRepository();
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = model.deleteFile("x.txt");

        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("x.txt"), outcome.parameters());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), outcomes);
        assertTrue(files.isEmpty());
    }

    @Test
    void withoutARepositoryTheDeletionIsRefused() {
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = model.deleteFile("a.txt");

        assertEquals("error.repository.none", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(outcome)), outcomes);
    }

    // mock: checks that the GUI action becomes a one-file removal
    @Test
    void deleteFileRemovesExactlyThatFile() {
        FileOperations operations = mock(FileOperations.class);
        when(operations.removeFiles(List.of("a.txt"))).thenReturn(OperationOutcome.success("files.removed", "a.txt"));
        FileModel mockedModel = new FileModel(operations, events);

        mockedModel.deleteFile("a.txt");

        verify(operations).removeFiles(List.of("a.txt"));
        verifyNoMoreInteractions(operations);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        FileOperations operations = mock(FileOperations.class);

        assertThrows(NullPointerException.class, () -> new FileModel(null, events));
        assertThrows(NullPointerException.class, () -> new FileModel(operations, null));
    }
}
