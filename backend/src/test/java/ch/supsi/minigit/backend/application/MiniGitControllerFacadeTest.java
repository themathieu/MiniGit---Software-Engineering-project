package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MiniGitControllerFacadeTest {


    @Test
    void createRepositoryReturnsTheOutcomeOfTheApplicationLayer() {
        OperationOutcome expected = OperationOutcome.success("repository.created", "project");
        MiniGitApplication application = mock(MiniGitApplication.class);
        when(application.createRepository("project")).thenReturn(expected);
        MiniGitControllerFacade facade = new MiniGitControllerFacade(application);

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

    @Test
    void hasActiveRepositoryDelegatesToTheApplicationLayer() {
        MiniGitApplication application = mock(MiniGitApplication.class);
        when(application.hasActiveRepository()).thenReturn(true);
        MiniGitControllerFacade facade = new MiniGitControllerFacade(application);

        assertTrue(facade.hasActiveRepository());
        verify(application).hasActiveRepository();
    }

    @Test
    void hasActiveRepositoryIsTrueOnlyAfterACreation() {
        MiniGitControllerFacade facade = new MiniGitControllerFacade(
                new MiniGitApplicationImpl(new DefaultRepositoryService()));

        assertFalse(facade.hasActiveRepository());
        facade.createRepository("project");
        assertTrue(facade.hasActiveRepository());
    }


}
