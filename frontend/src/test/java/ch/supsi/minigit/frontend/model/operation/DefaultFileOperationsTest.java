package ch.supsi.minigit.frontend.model.operation;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.FileContentResult;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.record;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class DefaultFileOperationsTest {

    // real collaborators: in-memory backend and publisher
    private final RepositoryService repositoryService = new DefaultRepositoryService();
    private final MiniGitApplication backend = new MiniGitApplicationImpl(repositoryService,
            new DefaultFileService(repositoryService), new DefaultVersionControlService(repositoryService),
            mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final FileOperations operations = new DefaultFileOperations(backend, new RepositoryStatePublisher(backend, events));
    private final List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

    @Test
    void addFilesPublishesTheNewFiles() {
        backend.createRepository();

        OperationOutcome outcome = operations.addFiles(List.of("a.txt", "b.txt"));

        assertTrue(outcome.success());
        assertEquals("files.created", outcome.messageKey());
        assertEquals(List.of(new FilesChangedEvent(SOURCE,
                List.of("a.txt", "b.txt"),
                List.of(new PendingFile("a.txt", PendingChange.NEW),
                        new PendingFile("b.txt", PendingChange.NEW)))), files);
    }

    @Test
    void aRefusedAddPublishesNothing() {
        backend.createRepository();
        operations.addFiles(List.of("a.txt"));
        files.clear();

        OperationOutcome outcome = operations.addFiles(List.of("a.txt"));

        assertEquals("error.file.duplicate", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertTrue(files.isEmpty());
    }

    @Test
    void removeFilesPublishesTheRemainingFiles() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt", "c.txt"));

        OperationOutcome outcome = operations.removeFiles(List.of("a.txt", "c.txt"));

        assertEquals("files.removed", outcome.messageKey());
        assertEquals(List.of(new FilesChangedEvent(SOURCE, List.of("b.txt"),
                List.of(new PendingFile("b.txt", PendingChange.NEW)))), files);
    }

    @Test
    void removingACommittedFilePublishesItAsRemoved() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt"));
        backend.commit("first", List.of("a.txt", "b.txt"));
        files.clear();

        OperationOutcome outcome = operations.removeFiles(List.of("a.txt"));

        assertEquals("files.removed", outcome.messageKey());
        assertEquals(List.of(new FilesChangedEvent(SOURCE, List.of("b.txt"),
                List.of(new PendingFile("a.txt", PendingChange.REMOVED)))), files);
    }

    @Test
    void aRefusedRemovePublishesNothing() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));

        OperationOutcome outcome = operations.removeFiles(List.of("a.txt", "missing.txt"));

        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("missing.txt"), outcome.parameters());
        assertTrue(files.isEmpty());
        assertEquals(List.of("a.txt"), backend.listFiles().files().stream().map(file -> file.name()).toList());
    }

    @Test
    void withoutARepositoryEveryOperationIsRefused() {
        assertEquals("error.repository.none", operations.addFiles(List.of("a.txt")).messageKey());
        assertEquals("error.repository.none", operations.removeFiles(List.of("a.txt")).messageKey());
        assertTrue(files.isEmpty());
    }

    @Test
    void theOperationsNeverPublishAnOutcomeOrTheRepository() {
        backend.createRepository();
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);

        operations.addFiles(List.of("a.txt"));
        operations.removeFiles(List.of("a.txt"));

        assertTrue(outcomes.isEmpty());
        assertTrue(repositories.isEmpty());
    }

    @Test
    void readFileReturnsTheSavedContentAndPublishesNothing() {
        backend.createRepository();
        operations.addFiles(List.of("a.txt"));
        backend.saveFileContent("a.txt", "hello");
        files.clear();

        FileContentResult result = operations.readFile("a.txt");

        assertEquals(Optional.of("hello"), result.content());
        assertTrue(files.isEmpty());
    }

    @Test
    void readFileOfAnUnknownFileReturnsTheError() {
        backend.createRepository();

        FileContentResult result = operations.readFile("x.txt");

        assertEquals("error.file.unknown", result.error().orElseThrow().messageKey());
    }

    @Test
    void saveFileReplacesTheContentAndPublishesTheFiles() {
        backend.createRepository();
        operations.addFiles(List.of("a.txt"));
        files.clear();

        OperationOutcome outcome = operations.saveFile("a.txt", "hello");

        assertTrue(outcome.success());
        assertEquals("files.saved", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(Optional.of("hello"), backend.getFileContent("a.txt").content());
        assertEquals(List.of(new FilesChangedEvent(SOURCE, List.of("a.txt"),
                List.of(new PendingFile("a.txt", PendingChange.NEW)))), files);
    }

    @Test
    void savingACommittedFileMarksItAsNeedingACommit() {
        backend.createRepository();
        operations.addFiles(List.of("a.txt", "b.txt"));
        backend.commit("first", List.of("a.txt", "b.txt"));
        files.clear();

        operations.saveFile("a.txt", "changed");

        assertEquals(List.of(new FilesChangedEvent(SOURCE, List.of("a.txt", "b.txt"),
                List.of(new PendingFile("a.txt", PendingChange.MODIFIED)))), files);
    }

    @Test
    void savingAnUnknownFileReturnsTheErrorAndPublishesNothing() {
        backend.createRepository();
        files.clear();

        OperationOutcome outcome = operations.saveFile("x.txt", "hello");

        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("x.txt"), outcome.parameters());
        assertTrue(files.isEmpty());
    }

    @Test
    void savingWithoutARepositoryIsRefused() {
        assertEquals("error.repository.none", operations.saveFile("a.txt", "hello").messageKey());
    }
}
