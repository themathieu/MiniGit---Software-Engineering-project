package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Repository;
import org.junit.jupiter.api.Test;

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

}