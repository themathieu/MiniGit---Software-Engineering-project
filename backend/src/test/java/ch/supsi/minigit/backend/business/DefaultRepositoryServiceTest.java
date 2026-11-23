package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Repository;
import org.junit.jupiter.api.Test;

import java.util.List;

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

        service.createRepository();

        Repository current = service.getCurrentRepository().orElseThrow();
        assertEquals(List.of(new Branch("main")), current.getBranches());
        assertEquals(new Branch("main"), current.getCurrentBranch());
    }

    @Test
    void createRepositoryReplacesThePreviousOne() throws DomainException {
        RepositoryService service = new DefaultRepositoryService();
        service.createRepository();
        Repository first = service.getCurrentRepository().orElseThrow();

        service.createRepository();

        assertNotSame(first, service.getCurrentRepository().orElseThrow());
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
        service.createRepository();

        assertSame(service.getCurrentRepository().orElseThrow(), service.requireCurrentRepository());
    }
}
