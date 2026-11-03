package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.EventRecorder.record;
import static org.junit.jupiter.api.Assertions.*;

class FileModelTest {

    private final MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final FileModel model = new FileModel(backend, new RepositoryStatePublisher(backend, events), events);

    @Test
    void createNewFilePublishesTheFilesAndTheOutcome() {
        backend.createRepository();
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = model.createNewFile("a.txt");

        assertTrue(outcome.success());
        assertEquals("files.created", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(new FilesChangedEvent(List.of("a.txt"))), files);
        assertEquals(List.of(new OperationCompletedEvent(outcome)), outcomes);
    }

    @Test
    void createNewFileDoesNotRepublishTheRepository() {
        backend.createRepository();
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);

        model.createNewFile("a.txt");

        assertTrue(repositories.isEmpty());
    }

    @Test
    void aDuplicateFilePublishesTheErrorAndTheUnchangedFiles() {
        backend.createRepository();
        model.createNewFile("a.txt");
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = model.createNewFile("a.txt");

        assertTrue(outcome.isError());
        assertEquals("error.file.duplicate", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(new FilesChangedEvent(List.of("a.txt"))), files);
        assertEquals(List.of(new OperationCompletedEvent(outcome)), outcomes);
    }

    @Test
    void withoutARepositoryTheFileIsRefused() {
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        OperationOutcome outcome = model.createNewFile("a.txt");

        assertEquals("error.repository.none", outcome.messageKey());
        assertEquals(List.of(new FilesChangedEvent(List.of())), files);
    }
}
