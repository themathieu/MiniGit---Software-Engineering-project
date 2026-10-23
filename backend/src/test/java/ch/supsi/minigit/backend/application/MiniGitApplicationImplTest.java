package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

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

    @Test
    void hasActiveRepositoryIsFalseWhenTheServiceHasNoRepository() {
        RepositoryService service = mock(RepositoryService.class);
        when(service.getCurrentRepository()).thenReturn(Optional.empty());
        MiniGitApplication application = new MiniGitApplicationImpl(service);

        assertFalse(application.hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryIsTrueWhenTheServiceHasARepository() throws DomainException {
        RepositoryService service = mock(RepositoryService.class);
        when(service.getCurrentRepository()).thenReturn(Optional.of(new Repository("project")));
        MiniGitApplication application = new MiniGitApplicationImpl(service);

        assertTrue(application.hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryFollowsTheRealServiceState() {
        MiniGitApplication application = new MiniGitApplicationImpl(new DefaultRepositoryService());

        assertFalse(application.hasActiveRepository());

        application.createRepository(" ");
        assertFalse(application.hasActiveRepository());

        application.createRepository("project");
        assertTrue(application.hasActiveRepository());
    }

    @Test
    void addFilesReturnsSuccessOutcomeWithFileNames() throws DomainException {
        RepositoryService service = mock(RepositoryService.class);
        MiniGitApplication application = new MiniGitApplicationImpl(service);

        OperationOutcome outcome = application.addFiles(List.of("file1", "file2"));

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.FILES_CREATED_KEY, outcome.messageKey());
        assertEquals(List.of("file1", "file2"), outcome.parameters());
        verify(service).addFiles(List.of("file1", "file2"));
    }

    @Test
    void addFilesTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        RepositoryService service = mock(RepositoryService.class);
        doThrow(new DomainException("error.file.duplicate", "file1"))
                .when(service).addFiles(List.of("file1"));
        MiniGitApplication application = new MiniGitApplicationImpl(service);

        OperationOutcome outcome = application.addFiles(List.of("file1"));

        assertTrue(outcome.isError());
        assertEquals("error.file.duplicate", outcome.messageKey());
        assertEquals(List.of("file1"), outcome.parameters());
    }

    @Test
    void addFilesWorksEndToEndWithTheRealService() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository("project");
        MiniGitApplication application = new MiniGitApplicationImpl(service);

        assertTrue(application.addFiles(List.of("README.md")).success());
        assertEquals("error.file.duplicate", application.addFiles(List.of("README.md")).messageKey());
    }

}