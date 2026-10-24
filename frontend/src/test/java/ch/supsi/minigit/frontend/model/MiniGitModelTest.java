package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MiniGitModelTest {

    private static MiniGitModel newModel() {
        return new MiniGitModel(new MiniGitApplicationImpl(new DefaultRepositoryService()));
    }

    @Test
    void createRepositoryDelegatesToTheInjectedBackend() {
        OperationOutcome expected = OperationOutcome.success("repository.created", "project");
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.createRepository("project")).thenReturn(expected);
        MiniGitModel model = new MiniGitModel(backend);

        OperationOutcome outcome = model.createRepository("project");

        assertSame(expected, outcome);
        verify(backend).createRepository("project");
    }

    @Test
    void hasActiveRepositoryDelegatesToTheInjectedBackend() {
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.hasActiveRepository()).thenReturn(true);
        MiniGitModel model = new MiniGitModel(backend);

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
    void thereIsNoCurrentRepositoryAtStartup() {
        MiniGitModel model = newModel();

        assertTrue(model.getCurrentRepositoryName().isEmpty());
        assertTrue(model.getLastOutcome().isEmpty());
    }

    @Test
    void createRepositoryStoresTheCurrentRepositoryAndTheOutcome() {
        MiniGitModel model = newModel();

        OperationOutcome outcome = model.createRepository("project");

        assertTrue(outcome.success());
        assertEquals("repository.created", outcome.messageKey());
        assertEquals("project", model.getCurrentRepositoryName().orElseThrow());
        assertEquals("main", model.getCurrentBranchName().orElseThrow());
        assertSame(outcome, model.getLastOutcome().orElseThrow());
    }

    @Test
    void aFailedCreationStoresTheErrorAndNoRepository() {
        MiniGitModel model = newModel();

        OperationOutcome outcome = model.createRepository("bad/name");

        assertTrue(outcome.isError());
        assertEquals("error.name.invalid", outcome.messageKey());
        assertTrue(model.getCurrentRepositoryName().isEmpty());
        assertSame(outcome, model.getLastOutcome().orElseThrow());
    }

    @Test
    void aFailedCreationKeepsThePreviousRepository() {
        MiniGitModel model = newModel();
        model.createRepository("first");

        OperationOutcome outcome = model.createRepository(" ");

        assertTrue(outcome.isError());
        assertEquals("first", model.getCurrentRepositoryName().orElseThrow());
    }

    @Test
    void creatingANewRepositoryReplacesTheCurrentOne() {
        MiniGitModel model = newModel();
        model.createRepository("first");

        model.createRepository("second");

        assertEquals("second", model.getCurrentRepositoryName().orElseThrow());
    }

    @Test
    void hasActiveRepositoryIsFalseAtStartup() {
        MiniGitModel model = newModel();

        assertFalse(model.hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryIsTrueAfterASuccessfulCreation() {
        MiniGitModel model = newModel();

        model.createRepository("project");

        assertTrue(model.hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryStaysFalseAfterAFailedCreation() {
        MiniGitModel model = newModel();

        model.createRepository("bad/name");

        assertFalse(model.hasActiveRepository());
    }

    @Test
    void executeCommandTouchCreatesFilesWhenRepositoryIsActive() {
        MiniGitModel model = newModel();
        model.createRepository("project");

        model.executeCommand("touch file1.txt file2.txt");

        OperationOutcome outcome = model.getLastOutcome().orElseThrow();
        assertTrue(outcome.success());
        assertEquals("files.created", outcome.messageKey());
        assertEquals(List.of("file1.txt", "file2.txt"), outcome.parameters());
    }

    @Test
    void executeCommandTouchFailsWhenNoActiveRepository() {
        MiniGitModel model = newModel();

        model.executeCommand("touch file1.txt");

        OperationOutcome outcome = model.getLastOutcome().orElseThrow();
        assertTrue(outcome.isError());
        assertEquals("error.repository.none", outcome.messageKey());
    }

    @Test
    void executeCommandTouchFailsOnDuplicateFile() {
        MiniGitModel model = newModel();
        model.createRepository("project");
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
            public OperationOutcome createRepository(String name) { return null; }
            @Override
            public boolean hasActiveRepository() { return false; }
            @Override
            public OperationOutcome addFiles(List<String> fileNames) {
                recordedCalls.add(fileNames);
                return expected;
            }
        };
        MiniGitModel model = new MiniGitModel(fakeBackend);

        model.executeCommand("touch f1");

        assertSame(expected, model.getLastOutcome().orElseThrow());
        assertEquals(List.of(List.of("f1")), recordedCalls);
    }
}