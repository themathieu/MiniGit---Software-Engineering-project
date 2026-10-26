package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.interpreter.BuiltInCommands;
import ch.supsi.minigit.frontend.interpreter.CommandResult;
import ch.supsi.minigit.frontend.interpreter.TestInterpreters;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MiniGitModelTest {

    private static MiniGitModel newModel() {
        return new MiniGitModel(new MiniGitApplicationImpl(new DefaultRepositoryService()), TestInterpreters.withoutCommands());
    }

    // a model whose interpreter knows the built-in commands, wired as in MainFx
    private static MiniGitModel modelWithCommands(MiniGitApplication backend) {
        return new MiniGitModel(backend, BuiltInCommands.interpreter(backend));
    }

    private static MiniGitModel modelWithCommands() {
        return modelWithCommands(new MiniGitApplicationImpl(new DefaultRepositoryService()));
    }

    // the outcome of the last command typed in the command line
    private static OperationOutcome lastCommandOutcome(MiniGitModel model) {
        return model.getLastCommandResult().orElseThrow().outcome();
    }

    // ---------- repository ----------

    @Test
    void createRepositoryDelegatesToTheInjectedBackend() {
        OperationOutcome expected = OperationOutcome.success("repository.created");
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.createRepository()).thenReturn(expected);
        MiniGitModel model = new MiniGitModel(backend, TestInterpreters.withoutCommands());

        OperationOutcome outcome = model.createRepository();

        assertSame(expected, outcome);
        verify(backend).createRepository();
    }

    @Test
    void hasActiveRepositoryDelegatesToTheInjectedBackend() {
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.hasActiveRepository()).thenReturn(true);
        MiniGitModel model = new MiniGitModel(backend, TestInterpreters.withoutCommands());

        assertTrue(model.hasActiveRepository());
        verify(backend).hasActiveRepository();
    }

    @Test
    void thereIsNoCurrentBranchAtStartup() {
        MiniGitModel model = newModel();

        assertTrue(model.getCurrentBranchName().isEmpty());
        assertTrue(model.getLastOutcome().isEmpty());
        assertTrue(model.getLastCommandResult().isEmpty());
    }

    @Test
    void createRepositoryStoresTheCurrentRepositoryAndTheOutcome() {
        MiniGitModel model = newModel();

        OperationOutcome outcome = model.createRepository();

        assertTrue(outcome.success());
        assertEquals("repository.created", outcome.messageKey());
        assertEquals("main", model.getCurrentBranchName().orElseThrow());
        assertSame(outcome, model.getLastOutcome().orElseThrow());
    }

    @Test
    void aFailedCreationStoresTheErrorAndNoCurrentBranch() {
        OperationOutcome error = OperationOutcome.error("error.name.invalid", "main");
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.createRepository()).thenReturn(error);
        MiniGitModel model = new MiniGitModel(backend, TestInterpreters.withoutCommands());

        OperationOutcome outcome = model.createRepository();

        assertSame(error, outcome);
        assertTrue(model.getCurrentBranchName().isEmpty());
        assertSame(outcome, model.getLastOutcome().orElseThrow());
    }

    @Test
    void hasActiveRepositoryIsFalseAtStartup() {
        assertFalse(newModel().hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryIsTrueAfterASuccessfulCreation() {
        MiniGitModel model = newModel();

        model.createRepository();

        assertTrue(model.hasActiveRepository());
    }

    // ---------- GUI "New file" ----------

    @Test
    void createNewFileStoresTheOutcomeOfTheGuiAction() {
        MiniGitModel model = newModel();
        model.createRepository();

        OperationOutcome outcome = model.createNewFile("a.txt");

        assertTrue(outcome.success());
        assertEquals("files.created", outcome.messageKey());
        assertSame(outcome, model.getLastOutcome().orElseThrow());
        assertTrue(model.getLastCommandResult().isEmpty());
        assertEquals(List.of("a.txt"), model.getCurrentBranchFileNames());
    }

    @Test
    void createNewFileFailsOnDuplicateFile() {
        MiniGitModel model = newModel();
        model.createRepository();
        model.createNewFile("a.txt");

        OperationOutcome outcome = model.createNewFile("a.txt");

        assertTrue(outcome.isError());
        assertEquals("error.file.duplicate", outcome.messageKey());
        assertSame(outcome, model.getLastOutcome().orElseThrow());
    }

    // ---------- command line ----------

    @Test
    void executeCommandStoresTheCurrentCommand() {
        MiniGitModel model = newModel();

        model.executeCommand("branch -l");

        assertEquals("branch -l", model.getCurrentCommand());
    }

    @Test
    void touchCreatesFilesWhenRepositoryIsActive() {
        MiniGitModel model = modelWithCommands();
        model.createRepository();

        model.executeCommand("touch file1.txt file2.txt");

        assertTrue(lastCommandOutcome(model).success());
        assertEquals(List.of("file1.txt", "file2.txt"), model.getCurrentBranchFileNames());
    }

    @Test
    void touchFailsWhenNoActiveRepository() {
        MiniGitModel model = modelWithCommands();

        model.executeCommand("touch file1.txt");

        OperationOutcome outcome = lastCommandOutcome(model);
        assertTrue(outcome.isError());
        assertEquals("error.repository.none", outcome.messageKey());
    }

    @Test
    void touchFailsOnDuplicateFile() {
        MiniGitModel model = modelWithCommands();
        model.createRepository();
        model.executeCommand("touch file1.txt");
        assertTrue(lastCommandOutcome(model).success());

        model.executeCommand("touch file1.txt");

        OperationOutcome outcome = lastCommandOutcome(model);
        assertTrue(outcome.isError());
        assertEquals("error.file.duplicate", outcome.messageKey());
    }

    @Test
    void touchDelegatesToTheInjectedBackend() {
        OperationOutcome expected = OperationOutcome.success("files.created", "f1");
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.addFiles(List.of("f1"))).thenReturn(expected);
        MiniGitModel model = modelWithCommands(backend);

        model.executeCommand("touch f1");

        assertSame(expected, lastCommandOutcome(model));
        verify(backend).addFiles(List.of("f1"));
    }

    @Test
    void anUnknownCommandStoresANotFoundError() {
        MiniGitModel model = modelWithCommands();

        model.executeCommand("foo a.txt");

        OperationOutcome outcome = lastCommandOutcome(model);
        assertTrue(outcome.isError());
        assertEquals("error.command.unknown", outcome.messageKey());
        assertEquals(List.of("foo"), outcome.parameters());
    }

    @Test
    void aWrongSyntaxStoresTheUsage() {
        MiniGitModel model = modelWithCommands();

        model.executeCommand("touch");

        OperationOutcome outcome = lastCommandOutcome(model);
        assertEquals("error.command.usage", outcome.messageKey());
        assertEquals(List.of("touch FILE..."), outcome.parameters());
    }

    @Test
    void aBlankLineStoresNoResult() {
        MiniGitModel model = modelWithCommands();

        model.executeCommand("   ");

        assertTrue(model.getLastCommandResult().isEmpty());
    }

    // ---------- command result ----------

    @Test
    void helpStoresItsOutput() {
        MiniGitModel model = modelWithCommands();

        model.executeCommand("help");

        CommandResult result = model.getLastCommandResult().orElseThrow();
        assertTrue(result.outcome().success());
        assertEquals(List.of("clear", "help", "touch FILE..."), result.output());
    }

    @Test
    void clearAsksToClearTheOutputArea() {
        MiniGitModel model = modelWithCommands();

        model.executeCommand("clear");

        CommandResult result = model.getLastCommandResult().orElseThrow();
        assertTrue(result.clearOutput());
        assertFalse(result.hasOutput());
    }

    @Test
    void aCommandDoesNotChangeTheOutcomeOfTheGuiActions() {
        MiniGitModel model = modelWithCommands();
        model.createRepository();
        model.consumeLastOutcome();

        model.executeCommand("touch a.txt");

        assertTrue(model.getLastOutcome().isEmpty());
        assertTrue(lastCommandOutcome(model).success());
    }

    @Test
    void consumeLastCommandResultReturnsTheResultOnlyOnce() {
        MiniGitModel model = modelWithCommands();
        model.executeCommand("help");

        assertTrue(model.consumeLastCommandResult().isPresent());
        assertTrue(model.consumeLastCommandResult().isEmpty());
    }

    @Test
    void aCommandWithoutOutputStillStoresItsOutcome() {
        MiniGitModel model = modelWithCommands();

        model.executeCommand("touch a.txt");

        CommandResult result = model.consumeLastCommandResult().orElseThrow();
        assertFalse(result.hasOutput());
        assertEquals("error.repository.none", result.outcome().messageKey());
    }
}