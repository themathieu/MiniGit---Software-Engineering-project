package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import org.junit.jupiter.api.Test;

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
}