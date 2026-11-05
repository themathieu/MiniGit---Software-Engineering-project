package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.interpreter.BuiltInCommands;
import ch.supsi.minigit.frontend.interpreter.CommandResult;
import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.EventRecorder.last;
import static ch.supsi.minigit.frontend.model.EventRecorder.record;
import static ch.supsi.minigit.frontend.model.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommandModelTest {

    private final ModelEventPublisher events = new ModelEventPublisher();
    private final MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());
    private final CommandModel model = modelWith(backend);
    private final List<CommandExecutedEvent> commands = record(events, CommandExecutedEvent.class);

    // wired as in MainFx: the interpreter knows the built-in commands
    private CommandModel modelWith(MiniGitApplication backend) {
        return new CommandModel(BuiltInCommands.interpreter(backend), new RepositoryStatePublisher(backend, events), events);
    }

    private OperationOutcome lastOutcome() {
        return last(commands).result().outcome();
    }

    @Test
    void touchPublishesTheNewFilesWhenARepositoryIsActive() {
        backend.createRepository();
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        model.executeCommand("touch file1.txt file2.txt");

        assertTrue(lastOutcome().success());
        assertEquals(List.of("file1.txt", "file2.txt"), last(files).fileNames());
    }

    @Test
    void aCommandPublishesTheRepositoryStateBeforeItsResult() {
        backend.createRepository();
        List<ModelEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, CommandExecutedEvent.class);

        model.executeCommand("touch a.txt");

        assertEquals(new RepositoryChangedEvent(true, "main"), published.get(0));
        assertEquals(new FilesChangedEvent(List.of("a.txt")), published.get(1));
        assertEquals(new CommandExecutedEvent(last(commands).result()), published.get(2));
        assertEquals(3, published.size());
    }

    @Test
    void touchFailsWhenNoRepositoryIsActive() {
        model.executeCommand("touch file1.txt");

        assertTrue(lastOutcome().isError());
        assertEquals("error.repository.none", lastOutcome().messageKey());
    }

    @Test
    void touchFailsOnADuplicateFile() {
        backend.createRepository();
        model.executeCommand("touch file1.txt");

        model.executeCommand("touch file1.txt");

        assertEquals("error.file.duplicate", lastOutcome().messageKey());
        assertEquals(List.of("file1.txt"), lastOutcome().parameters());
    }

    // mock: checks that the typed arguments reach the backend unchanged
    @Test
    void touchPublishesTheOutcomeOfTheInjectedBackend() {
        OperationOutcome expected = OperationOutcome.success("files.created", "f1");
        MiniGitApplication mockedBackend = mock(MiniGitApplication.class);
        when(mockedBackend.addFiles(List.of("f1"))).thenReturn(expected);
        CommandModel mockedModel = modelWith(mockedBackend);

        mockedModel.executeCommand("touch f1");

        assertSame(expected, lastOutcome());
    }

    @Test
    void rmRemovesTheFilesAndPublishesTheRemainingOnes() {
        backend.createRepository();
        backend.addFiles("a.txt", "b.txt", "c.txt");
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        model.executeCommand("rm a.txt c.txt");

        assertTrue(lastOutcome().success());
        assertEquals(List.of("b.txt"), last(files).fileNames());
    }

    @Test
    void rmWithAnUnknownFileRemovesNothing() {
        backend.createRepository();
        backend.addFiles("a.txt");
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        model.executeCommand("rm a.txt missing.txt");

        assertEquals("error.file.unknown", lastOutcome().messageKey());
        assertEquals(List.of("missing.txt"), lastOutcome().parameters());
        assertEquals(List.of("a.txt"), last(files).fileNames());
    }

    @Test
    void rmFailsWhenNoRepositoryIsActive() {
        model.executeCommand("rm a.txt");

        assertTrue(lastOutcome().isError());
        assertEquals("error.repository.none", lastOutcome().messageKey());
    }

    @Test
    void rmWithoutFilesPublishesTheUsage() {
        model.executeCommand("rm");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("rm FILE..."), lastOutcome().parameters());
    }

    @Test
    void rmWithAnOptionPublishesTheUsage() {
        backend.createRepository();
        backend.addFiles("a.txt");
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        model.executeCommand("rm -f a.txt");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("rm FILE..."), lastOutcome().parameters());
        assertEquals(List.of("a.txt"), last(files).fileNames());
    }

    @Test
    void aSuccessfulRmHasNoOutput() {
        backend.createRepository();
        backend.addFiles("a.txt");

        model.executeCommand("rm a.txt");

        assertFalse(last(commands).result().hasOutput());
    }

    @Test
    void anUnknownCommandPublishesANotFoundError() {
        model.executeCommand("foo a.txt");

        assertEquals("error.command.unknown", lastOutcome().messageKey());
        assertEquals(List.of("foo"), lastOutcome().parameters());
    }

    @Test
    void aWrongSyntaxPublishesTheUsage() {
        model.executeCommand("touch");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("touch FILE..."), lastOutcome().parameters());
    }

    @Test
    void aBlankLinePublishesNothing() {
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);

        model.executeCommand("   ");

        assertTrue(commands.isEmpty());
        assertTrue(repositories.isEmpty());
    }

    @Test
    void helpPublishesItsOutput() {
        model.executeCommand("help");

        CommandResult result = last(commands).result();
        assertTrue(result.outcome().success());
        assertEquals(List.of("clear", "help", "rm FILE...", "touch FILE..."), result.output());
    }

    @Test
    void clearAsksToClearTheOutputArea() {
        model.executeCommand("clear");

        CommandResult result = last(commands).result();
        assertTrue(result.clearOutput());
        assertFalse(result.hasOutput());
    }

    @Test
    void eachCommandIsPublishedOnce() {
        model.executeCommand("help");

        assertEquals(1, commands.size());
    }

    @Test
    void aCommandDoesNotPublishTheOutcomeOfAGuiAction() {
        backend.createRepository();
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        model.executeCommand("touch a.txt");

        assertTrue(outcomes.isEmpty());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        RepositoryStatePublisher state = new RepositoryStatePublisher(backend, events);

        assertThrows(NullPointerException.class, () -> new CommandModel(null, state, events));
        assertThrows(NullPointerException.class, () -> new CommandModel(BuiltInCommands.interpreter(backend), null, events));
        assertThrows(NullPointerException.class, () -> new CommandModel(BuiltInCommands.interpreter(backend), state, null));
    }


}