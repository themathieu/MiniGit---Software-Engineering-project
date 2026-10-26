package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.frontend.interpreter.*;
import ch.supsi.minigit.frontend.interpreter.handlers.HelpCommandHandler;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MiniGitModelTest {

    private static MiniGitModel newModel() {
        return new MiniGitModel(new MiniGitApplicationImpl(new DefaultRepositoryService()), TestInterpreters.withoutCommands());
    }

    // a model whose interpreter knows touch, wired as in MainFx
    private static MiniGitModel modelWithTouch(MiniGitApplication backend) {
        CommandRegistry registry = new CommandRegistry();
        registry.register(BuiltInCommandsContracts.TOUCH_CONTRACT, cmd -> CommandResult.of(backend.addFiles(cmd.arguments())));
        return new MiniGitModel(backend, TestInterpreters.with(registry));
    }

    private static MiniGitModel modelWithTouch() {
        return modelWithTouch(new MiniGitApplicationImpl(new DefaultRepositoryService()));
    }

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
    void executeCommandStoresTheCurrentCommand() {
        MiniGitModel model = newModel();

        model.executeCommand("branch -l");

        assertEquals("branch -l", model.getCurrentCommand());
    }

    @Test
    void thereIsNoCurrentBranchAtStartup() {
        MiniGitModel model = newModel();

        assertTrue(model.getCurrentBranchName().isEmpty());
        assertTrue(model.getLastOutcome().isEmpty());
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
        MiniGitModel model = newModel();

        assertFalse(model.hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryIsTrueAfterASuccessfulCreation() {
        MiniGitModel model = newModel();

        model.createRepository();

        assertTrue(model.hasActiveRepository());
    }


    @Test
    void executeCommandTouchCreatesFilesWhenRepositoryIsActive() {
        MiniGitModel model = modelWithTouch();
        model.createRepository();

        model.executeCommand("touch file1.txt file2.txt");

        OperationOutcome outcome = model.getLastOutcome().orElseThrow();
        assertTrue(outcome.success());
        assertEquals("files.created", outcome.messageKey());
        assertEquals(List.of("file1.txt", "file2.txt"), outcome.parameters());
    }

    @Test
    void executeCommandTouchFailsWhenNoActiveRepository() {
        MiniGitModel model = modelWithTouch();

        model.executeCommand("touch file1.txt");

        OperationOutcome outcome = model.getLastOutcome().orElseThrow();
        assertTrue(outcome.isError());
        assertEquals("error.repository.none", outcome.messageKey());
    }

    @Test
    void executeCommandTouchFailsOnDuplicateFile() {
        MiniGitModel model = modelWithTouch();
        model.createRepository();
        model.executeCommand("touch file1.txt");
        assertTrue(model.getLastOutcome().orElseThrow().success());

        model.executeCommand("touch file1.txt");

        OperationOutcome outcome = model.getLastOutcome().orElseThrow();
        assertTrue(outcome.isError());
        assertEquals("error.file.duplicate", outcome.messageKey());
    }

    @Test
    void executeCommandTouchDelegatesToInjectedBackend() {
        java.util.List<java.util.List<String>> recordedCalls = new java.util.ArrayList<>();
        OperationOutcome expected = OperationOutcome.success("files.created", "f1");
        MiniGitApplication fakeBackend = new MiniGitApplication() {
            @Override
            public OperationOutcome createRepository() { return null; }
            @Override
            public boolean hasActiveRepository() { return false; }
            @Override
            public OperationOutcome addFiles(List<String> fileNames) {
                recordedCalls.add(fileNames);
                return expected;
            }

            @Override
            public List<TextFile> listFiles(List<String> names) throws DomainException {
                return List.of();
            }
        };
        MiniGitModel model = modelWithTouch(fakeBackend);

        model.executeCommand("touch f1");

        assertSame(expected, model.getLastOutcome().orElseThrow());
        assertEquals(List.of(List.of("f1")), recordedCalls);
    }

    @Test
    void anUnknownCommandStoresANotFoundError() {
        MiniGitModel model = modelWithTouch();

        model.executeCommand("foo a.txt");

        OperationOutcome outcome = model.getLastOutcome().orElseThrow();
        assertTrue(outcome.isError());
        assertEquals("error.command.unknown", outcome.messageKey());
        assertEquals(List.of("foo"), outcome.parameters());
    }

    @Test
    void aWrongSyntaxStoresTheUsage() {
        MiniGitModel model = modelWithTouch();

        model.executeCommand("touch");

        OperationOutcome outcome = model.getLastOutcome().orElseThrow();
        assertEquals("error.command.usage", outcome.messageKey());
        assertEquals(List.of("touch FILE..."), outcome.parameters());
    }

    @Test
    void aBlankLineStoresNoOutcome() {
        MiniGitModel model = modelWithTouch();

        model.executeCommand("   ");

        assertTrue(model.getLastOutcome().isEmpty());
    }

    private static MiniGitModel newModelWithHelpAndTouch() {
        MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());
        CommandRegistry registry = new CommandRegistry();
        registry.register(BuiltInCommandsContracts.HELP_CONTRACT, new HelpCommandHandler(registry));
        registry.register(BuiltInCommandsContracts.TOUCH_CONTRACT,
                cmd -> CommandResult.of(backend.addFiles(cmd.arguments())));
        CommandInterpreter interpreter =
                new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
        return new MiniGitModel(backend, interpreter);
    }

    @Test
    void helpStoresTheListOfCommandsAndNoMessage() {
        MiniGitModel model = newModelWithHelpAndTouch();

        model.executeCommand("help");

        assertEquals(List.of("help", "touch FILE..."), model.consumeLastCommandOutput());
        assertTrue(model.getLastOutcome().isEmpty());
    }

    @Test
    void theCommandOutputIsReturnedOnlyOnce() {
        MiniGitModel model = newModelWithHelpAndTouch();
        model.executeCommand("help");

        model.consumeLastCommandOutput();

        assertTrue(model.consumeLastCommandOutput().isEmpty());
    }

    @Test
    void aCommandWithoutOutputStillStoresItsOutcome() {
        MiniGitModel model = newModelWithHelpAndTouch();

        model.executeCommand("touch a.txt");

        assertTrue(model.consumeLastCommandOutput().isEmpty());
        assertEquals("error.repository.none", model.getLastOutcome().orElseThrow().messageKey());
    }
}
