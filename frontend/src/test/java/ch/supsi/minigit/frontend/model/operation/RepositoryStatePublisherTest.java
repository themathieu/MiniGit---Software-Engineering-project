package ch.supsi.minigit.frontend.model.operation;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.FileListResult;
import ch.supsi.minigit.backend.application.FileInfo;
import ch.supsi.minigit.backend.application.BranchStatusResult;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.AbstractEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryReplacedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.record;
import static ch.supsi.minigit.frontend.model.event.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RepositoryStatePublisherTest {

    // real collaborators: the in-memory backend is fast and deterministic
    private final RepositoryService repositoryService = new DefaultRepositoryService();
    private final MiniGitApplication backend = new MiniGitApplicationImpl(repositoryService,
            new DefaultFileService(repositoryService), new DefaultVersionControlService(repositoryService),
            mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final RepositoryStatePublisher state = new RepositoryStatePublisher(backend, events);

    @Test
    void withoutARepositoryItPublishesNoActiveRepositoryAndNoFiles() {
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        state.publishAll();

        assertEquals(List.of(new RepositoryChangedEvent(SOURCE, false, "")), repositories);
        assertEquals(List.of(new FilesChangedEvent(SOURCE, List.of())), files);
    }

    @Test
    void withARepositoryItPublishesItsCurrentBranch() {
        backend.createRepository();
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);

        state.publishAll();

        assertEquals(List.of(new RepositoryChangedEvent(SOURCE, true, "main")), repositories);
    }

    @Test
    void publishAllPublishesTheRepositoryBeforeItsFiles() {
        backend.createRepository();
        List<AbstractEvent> published = recordInOrder(events, RepositoryChangedEvent.class, FilesChangedEvent.class);

        state.publishAll();

        assertEquals(List.of(new RepositoryChangedEvent(SOURCE, true, "main"), new FilesChangedEvent(SOURCE, List.of())), published);
    }

    @Test
    void publishFilesPublishesOnlyTheFilesOfTheCurrentBranch() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt"));
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        state.publishFiles();

        assertEquals(List.of(new FilesChangedEvent(SOURCE,
                List.of("a.txt", "b.txt"),
                List.of(new PendingFile("a.txt", PendingChange.NEW),
                        new PendingFile("b.txt", PendingChange.NEW)))), files);
        assertTrue(repositories.isEmpty());
    }

    @Test
    void publishFilesPublishesTheFilesThatStillNeedACommit() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt"));
        backend.commit("first", List.of("a.txt"));
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        state.publishFiles();

        assertEquals(List.of(new FilesChangedEvent(SOURCE,
                List.of("a.txt", "b.txt"),
                List.of(new PendingFile("b.txt", PendingChange.NEW)))), files);
    }

    @Test
    void publishFilesCarriesModifiedAndRemovedPendingChanges() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt", "c.txt"));
        backend.commit("first", List.of("a.txt", "b.txt", "c.txt"));
        backend.saveFileContent("b.txt", "changed");
        backend.removeFiles(List.of("a.txt"));
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        state.publishFiles();

        assertEquals(List.of(new FilesChangedEvent(SOURCE,
                List.of("b.txt", "c.txt"),
                List.of(new PendingFile("b.txt", PendingChange.MODIFIED),
                        new PendingFile("a.txt", PendingChange.REMOVED)))), files);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new RepositoryStatePublisher(null, events));
        assertThrows(NullPointerException.class, () -> new RepositoryStatePublisher(backend, null));
    }

    @Test
    void publishReplacedAnnouncesTheReplacementBeforeTheNewState() {
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryReplacedEvent.class, RepositoryChangedEvent.class, FilesChangedEvent.class);

        state.publishReplaced();

        assertEquals(List.of(RepositoryReplacedEvent.class, RepositoryChangedEvent.class, FilesChangedEvent.class),
                published.stream().map(Object::getClass).toList());
    }

    @Test
    void aFailedFileListIsReportedAndNoFilesArePublished() {
        MiniGitApplication failing = mock(MiniGitApplication.class);
        OperationOutcome error = OperationOutcome.error("error.repository.store", "project");
        when(failing.hasActiveRepository()).thenReturn(true);
        when(failing.listFiles()).thenReturn(FileListResult.error(error));
        when(failing.branchStatus()).thenReturn(BranchStatusResult.of(List.of()));
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        new RepositoryStatePublisher(failing, events).publishFiles();

        assertTrue(files.isEmpty());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, error)), outcomes);
    }

    @Test
    void aFailedBranchStatusIsReportedAndNoFilesArePublished() {
        MiniGitApplication failing = mock(MiniGitApplication.class);
        OperationOutcome error = OperationOutcome.error("error.repository.none");
        when(failing.hasActiveRepository()).thenReturn(true);
        when(failing.listFiles()).thenReturn(FileListResult.of(List.of(new FileInfo("a.txt"))));
        when(failing.branchStatus()).thenReturn(BranchStatusResult.error(error));
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        new RepositoryStatePublisher(failing, events).publishFiles();

        assertTrue(files.isEmpty());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, error)), outcomes);
    }
}
