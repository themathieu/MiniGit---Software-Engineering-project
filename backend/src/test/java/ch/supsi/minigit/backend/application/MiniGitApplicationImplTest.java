package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MiniGitApplicationImplTest {
    @Test
    void createRepositoryReturnsSuccessOutcomeWithTheRepositoryName() throws DomainException {
        RepositoryService service = mock(RepositoryService.class);
        MiniGitApplication application = new MiniGitApplicationImpl(service);

        OperationOutcome outcome = application.createRepository("project");

        assertTrue(outcome.success());
        assertEquals("repository.created", outcome.messageKey());
        assertEquals(List.of("project"), outcome.parameters());
        verify(service).createRepository("project");
    }

    @Test
    void createRepositoryTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        RepositoryService service = mock(RepositoryService.class);
        doThrow(new DomainException("error.name.invalid", "bad name")).when(service).createRepository("bad name");
        MiniGitApplication application = new MiniGitApplicationImpl(service);

        OperationOutcome outcome = application.createRepository("bad name");

        assertTrue(outcome.isError());
        assertEquals("error.name.invalid", outcome.messageKey());
        assertEquals(List.of("bad name"), outcome.parameters());
    }

    @Test
    void createRepositoryWorksEndToEndWithTheRealService() {
        MiniGitApplication application = new MiniGitApplicationImpl(new DefaultRepositoryService());

        assertTrue(application.createRepository("project").success());
        assertEquals("error.name.blank", application.createRepository(" ").messageKey());
    }

}