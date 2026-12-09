package ch.supsi.minigit.frontend.model.operation;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.CommandApplication;
import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.backend.application.CommandApplicationImpl;
import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.interpreter.BuiltInCommands;
import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.AbstractEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DefaultCommandOperationsTest {

    private final ModelEventPublisher events = new ModelEventPublisher();
    private final RepositoryService repositoryService = new DefaultRepositoryService();
    private final FileService fileService = new DefaultFileService(repositoryService);
    private final VersionControlService versionControlService = new DefaultVersionControlService(repositoryService);
    private final MiniGitApplication backend = new MiniGitApplicationImpl(
            repositoryService, fileService, versionControlService,
            mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    private final RepositoryStatePublisher state = new RepositoryStatePublisher(backend, events);
    // wired as in MainFx: the interpreter of the backend on the real in-memory backend
    private final CommandOperations operations =
            new DefaultCommandOperations(new CommandApplicationImpl(BuiltInCommands.interpreter(fileService, versionControlService)), state);
    private final List<AbstractEvent> published = recordInOrder(events, RepositoryChangedEvent.class, FilesChangedEvent.class);

    @Test
    void aCommandThatChangesTheStatePublishesTheNewStateAndReturnsTheResult() {
        backend.createRepository();

        CommandResult result = operations.execute("touch a.txt").orElseThrow();

        assertTrue(result.outcome().success());
        assertEquals(List.of(
                new RepositoryChangedEvent(SOURCE, true, "main"),
                new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of(new PendingFile("a.txt", PendingChange.NEW)))), published);
    }

    @Test
    void aRefusedCommandPublishesNothing() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));

        CommandResult result = operations.execute("touch a.txt").orElseThrow();

        assertEquals("error.file.duplicate", result.outcome().messageKey());
        assertTrue(published.isEmpty());
    }

    @Test
    void aCommandThatChangesNothingPublishesNothing() {
        backend.createRepository();

        assertTrue(operations.execute("help").orElseThrow().outcome().success());
        assertTrue(operations.execute("clear").orElseThrow().clearOutput());
        assertTrue(published.isEmpty());
    }

    @Test
    void aBlankLineHasNoResultAndPublishesNothing() {
        assertTrue(operations.execute("   ").isEmpty());
        assertTrue(published.isEmpty());
    }

    // mock: the point is to forward the line unchanged and to ask the backend for the state only when told so
    @Test
    void theLineIsForwardedAndTheStateIsReadOnlyWhenTheCommandChangedIt() {
        CommandApplication commands = mock(CommandApplication.class);
        CommandResult changed = CommandResult.modification(OperationOutcome.success("files.created", "a.txt"));
        when(commands.execute("touch a.txt")).thenReturn(Optional.of(changed));
        RepositoryStatePublisher statePublisher = mock(RepositoryStatePublisher.class);

        Optional<CommandResult> result = new DefaultCommandOperations(commands, statePublisher).execute("touch a.txt");

        assertSame(changed, result.orElseThrow());
        verify(statePublisher).publishAll();
    }

    @Test
    void nullCollaboratorsAreRejected() {
        CommandApplication commands = mock(CommandApplication.class);

        assertThrows(NullPointerException.class, () -> new DefaultCommandOperations(null, state));
        assertThrows(NullPointerException.class, () -> new DefaultCommandOperations(commands, null));
    }

    @Test
    void theSynopsesAreTheLinesOfHelpAndPublishNothing() {
        List<String> synopses = operations.commandSynopses();

        assertEquals(operations.execute("help").orElseThrow().output(), synopses);
        assertTrue(synopses.contains("touch FILE..."));
        assertTrue(published.isEmpty());
    }
}
