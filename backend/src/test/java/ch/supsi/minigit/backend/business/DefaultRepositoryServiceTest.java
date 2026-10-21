package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.FileState;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DefaultRepositoryServiceTest {

    @Test
    void thereIsNoCurrentRepositoryBeforeTheFirstCreation() {
        RepositoryService service = new DefaultRepositoryService();

        assertTrue(service.getCurrentRepository().isEmpty());
    }

    @Test
    void createRepositoryMakesItTheCurrentOneWithMainAsCurrentBranch() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();

        service.createRepository("project");

        Repository current = service.getCurrentRepository().orElseThrow();
        assertEquals("project", current.getName());
        assertEquals(List.of(new Branch("main")), current.getBranches());
        assertEquals(new Branch("main"), current.getCurrentBranch());
    }


    @Test
    void createRepositoryRejectsAnInvalidNameAndLeavesNoCurrentRepository() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.createRepository("bad name"));

        assertEquals("error.name.invalid", e.getMessageKey());
        assertEquals(List.of("bad name"), e.getParameters());
        assertEquals(Optional.empty(), service.getCurrentRepository());
    }

    @Test
    void createRepositoryReplacesThePreviousOne() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository("first");

        service.createRepository("second");

        assertEquals("second", service.getCurrentRepository().orElseThrow().getName());
    }

    @Test
    void aFailedCreationKeepsThePreviousRepository() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository("first");

        Repository first = service.getCurrentRepository().orElseThrow();

        assertThrows(DomainException.class, () -> service.createRepository(" "));

        assertSame(first, service.getCurrentRepository().orElseThrow());
    }

    @Test
    void requireCurrentRepositoryRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, service::requireCurrentRepository);

        assertEquals("error.repository.none", e.getMessageKey());
        assertEquals(List.of(), e.getParameters());
    }

    @Test
    void requireCurrentRepositoryReturnsTheActiveRepository() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository("project");

        assertSame(service.getCurrentRepository().orElseThrow(), service.requireCurrentRepository());
    }


    private static final Instant NOW = Instant.parse("2026-10-21T09:00:00Z");

    private static RepositoryService serviceWithRepository() throws DomainException {
        RepositoryService service = new DefaultRepositoryService(Clock.fixed(NOW, ZoneOffset.UTC));
        service.createRepository("project");
        return service;
    }

    private static List<String> fileNames(RepositoryService service) throws DomainException {
        return service.requireCurrentRepository().getCurrentBranch().getFiles().stream()
                .map(TextFile::getName)
                .toList();
    }

    @Test
    void addFilesRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.addFiles(List.of("README.md")));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void addFilesAddsAnEmptyNewFileToTheCurrentBranch() throws DomainException {
        RepositoryService service = serviceWithRepository();

        service.addFiles(List.of("README.md"));

        TextFile file = service.requireCurrentRepository().getCurrentBranch().findFile("README.md").orElseThrow();
        assertEquals("", file.getContent());
        assertEquals(FileState.NEW, file.getState());
        assertEquals(NOW, file.getLastModified());
    }

    @Test
    void addFilesAddsSeveralFilesInTheGivenOrder() throws DomainException {
        RepositoryService service = serviceWithRepository();

        service.addFiles(List.of("b.txt", "a.txt"));
        service.addFiles(List.of("c.txt"));

        assertEquals(List.of("b.txt", "a.txt", "c.txt"), fileNames(service));
    }

    @Test
    void addFilesRejectsAnInvalidNameAndAddsNothing() throws DomainException {
        RepositoryService service = serviceWithRepository();

        DomainException e = assertThrows(DomainException.class,
                () -> service.addFiles(List.of("ok.txt", "bad/name", "other.txt")));

        assertEquals("error.name.invalid", e.getMessageKey());
        assertEquals(List.of("bad/name"), e.getParameters());
        assertEquals(List.of(), fileNames(service));
    }

    @Test
    void addFilesRejectsANameAlreadyInTheBranchAndAddsNothing() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("README.md"));

        DomainException e = assertThrows(DomainException.class,
                () -> service.addFiles(List.of("new.txt", "README.md")));

        assertEquals(Branch.DUPLICATE_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("README.md"), e.getParameters());
        assertEquals(List.of("README.md"), fileNames(service));
    }

    @Test
    void addFilesRejectsTheSameNameTwiceInOneCallAndAddsNothing() throws DomainException {
        RepositoryService service = serviceWithRepository();

        DomainException e = assertThrows(DomainException.class,
                () -> service.addFiles(List.of("a.txt", "a.txt")));

        assertEquals(Branch.DUPLICATE_FILE_KEY, e.getMessageKey());
        assertEquals(List.of(), fileNames(service));
    }

    @Test
    void addFilesWithAnEmptyListChangesNothing() throws DomainException {
        RepositoryService service = serviceWithRepository();

        service.addFiles(List.of());

        assertEquals(List.of(), fileNames(service));
    }

}