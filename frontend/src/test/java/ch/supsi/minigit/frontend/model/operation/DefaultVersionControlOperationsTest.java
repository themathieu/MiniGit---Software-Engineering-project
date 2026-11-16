package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.*;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultVersionControlOperationsTest {

    // real collaborator: in-memory backend
    private final MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());
    private final VersionControlOperations operations = new DefaultVersionControlOperations(backend);

    @Test
    void commitCommitsTheFilesAndReturnsTheBackendOutcome() {
        backend.createRepository();
        backend.addFiles("a.txt", "b.txt");

        OperationOutcome outcome = operations.commit("first", List.of("a.txt", "b.txt"));

        assertTrue(outcome.success());
        assertEquals("files.committed", outcome.messageKey());
        assertEquals(List.of("a.txt", "b.txt"), outcome.parameters());
    }

    @Test
    void successfulCommitRefreshesFilesSoCommittedFilesAreNoLongerPending() {
        backend.createRepository();
        backend.addFiles("a.txt");
        ModelEventPublisher events = new ModelEventPublisher();
        RepositoryStatePublisher state = new RepositoryStatePublisher(backend, events);
        VersionControlOperations operationsWithState =
                new DefaultVersionControlOperations(backend, state);
        List<FilesChangedEvent> files = new java.util.ArrayList<>();
        events.subscribe(FilesChangedEvent.class, files::add);

        OperationOutcome outcome = operationsWithState.commit("first", List.of("a.txt"));

        assertTrue(outcome.success());
        assertEquals(List.of(new FilesChangedEvent(List.of("a.txt"), List.of())), files);
    }

    @Test
    void aRefusedCommitReturnsTheBackendErrorWithItsParameters() {
        backend.createRepository();
        backend.addFiles("a.txt");

        OperationOutcome unknown = operations.commit("first", List.of("x.txt"));
        assertEquals("error.file.unknown", unknown.messageKey());
        assertEquals(List.of("x.txt"), unknown.parameters());

        assertEquals("error.commit.message.blank", operations.commit("", List.of("a.txt")).messageKey());
    }

    @Test
    void commitWithoutARepositoryIsRefused() {
        assertEquals("error.repository.none", operations.commit("first", List.of("a.txt")).messageKey());
    }

    @Test
    void aNullBackendIsRejected() {
        assertThrows(NullPointerException.class, () -> new DefaultVersionControlOperations(null));
    }

    @Test
    void branchStatusReturnsThePendingFilesFromTheBackend() {
        backend.createRepository();
        backend.addFiles("a.txt", "b.txt");

        BranchStatusResult result = operations.branchStatus();

        assertTrue(result.success());
        assertEquals(List.of(
                new PendingFile("a.txt", PendingChange.NEW),
                new PendingFile("b.txt", PendingChange.NEW)), result.pendingFiles());
    }

    @Test
    void branchStatusWithoutARepositoryReturnsTheNoRepositoryError() {
        BranchStatusResult result = operations.branchStatus();

        assertFalse(result.success());
        assertEquals("error.repository.none", result.error().orElseThrow().messageKey());
    }

    @Test
    void branchStatusReturnsEmptyWhenNothingIsPending() {
        backend.createRepository();
        backend.addFiles("a.txt");
        operations.commit("first", List.of("a.txt"));

        BranchStatusResult result = operations.branchStatus();

        assertTrue(result.success());
        assertTrue(result.pendingFiles().isEmpty());
    }

    @Test
    void listBranchesReturnsTheBranchesFromTheBackend() {
        backend.createRepository();

        BranchListResult result = operations.listBranches();

        assertTrue(result.success());
        assertEquals(List.of("main"), result.branchNames());
        assertEquals(java.util.Optional.of("main"), result.currentBranchName());
    }

    @Test
    void listBranchesWithoutARepositoryReturnsTheNoRepositoryError() {
        BranchListResult result = operations.listBranches();

        assertFalse(result.success());
        assertEquals("error.repository.none", result.error().orElseThrow().messageKey());
    }
}
