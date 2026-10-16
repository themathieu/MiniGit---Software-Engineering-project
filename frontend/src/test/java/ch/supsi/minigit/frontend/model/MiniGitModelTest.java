package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.MiniGitControllerFacade;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MiniGitModelTest {

    private static MiniGitModel newModel() {
        MiniGitControllerFacade facade =
                new MiniGitControllerFacade(new MiniGitApplicationImpl(new DefaultRepositoryService())) {};
        return new MiniGitModel(facade);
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