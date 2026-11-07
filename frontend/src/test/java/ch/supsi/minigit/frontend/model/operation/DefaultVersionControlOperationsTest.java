package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.model.event.ModelEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.record;
import static org.junit.jupiter.api.Assertions.*;

class DefaultVersionControlOperationsTest {

    // real collaborators: in-memory backend and publisher
    private final MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final VersionControlOperations operations = new DefaultVersionControlOperations(backend);
    private final List<ModelEvent> published = record(events, ModelEvent.class);

    @Test
    void commitCommitsTheFilesAndPublishesNothing() {
        backend.createRepository();
        backend.addFiles("a.txt", "b.txt");

        OperationOutcome outcome = operations.commit("first", List.of("a.txt", "b.txt"));

        assertTrue(outcome.success());
        assertEquals("files.committed", outcome.messageKey());
        assertEquals(List.of("a.txt", "b.txt"), outcome.parameters());
        assertTrue(published.isEmpty());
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
}
