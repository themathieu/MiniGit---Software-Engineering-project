package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MiniGitControllerFacadeTest {


    @Test
    void createRepositoryReturnsTheOutcomeOfTheApplicationLayer() {
        OperationOutcome expected = OperationOutcome.success("repository.created", "project");
        MiniGitApplication fakeApplication = name -> expected;
        MiniGitControllerFacade facade = new MiniGitControllerFacade(fakeApplication);

        OperationOutcome outcome = facade.createRepository("project");

        assertSame(expected, outcome);
    }

    @Test
    void createRepositoryReturnsSuccessWithTheRealApplicationLayer() {
        MiniGitControllerFacade facade = new MiniGitControllerFacade(
                new MiniGitApplicationImpl(new DefaultRepositoryService()));

        OperationOutcome outcome = facade.createRepository("project");

        assertTrue(outcome.success());
        assertEquals("repository.created", outcome.messageKey());
        assertEquals(List.of("project"), outcome.parameters());
    }

    @Test
    void createRepositoryReturnsErrorForABlankName() {
        MiniGitControllerFacade facade = new MiniGitControllerFacade(
                new MiniGitApplicationImpl(new DefaultRepositoryService()));

        OperationOutcome outcome = facade.createRepository(" ");

        assertTrue(outcome.isError());
        assertEquals("error.name.blank", outcome.messageKey());
    }

    @Test
    void createRepositoryReturnsErrorForAnInvalidName() {
        MiniGitControllerFacade facade = new MiniGitControllerFacade(
                new MiniGitApplicationImpl(new DefaultRepositoryService()));

        OperationOutcome outcome = facade.createRepository("bad/name");

        assertTrue(outcome.isError());
        assertEquals("error.name.invalid", outcome.messageKey());
        assertEquals(List.of("bad/name"), outcome.parameters());
    }


}
