package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Test
    void newRepositoryHasNameAndMainAsOnlyAndCurrentBranch() throws DomainException {
        Repository repo = new Repository();

        assertEquals(List.of(new Branch("main")), repo.getBranches());
        assertEquals(new Branch("main"), repo.getCurrentBranch());

    }


    @Test
    void getBranchesIsNotModifiableFromOutside() throws DomainException {
        Repository repo = new Repository();
        List<Branch> branches = repo.getBranches();

        assertThrows(UnsupportedOperationException.class, () -> branches.add(new Branch("dev")));
    }

    @Test
    void addBranchAppendsTheBranchWithoutChangingTheCurrentOne() throws DomainException {
        Repository repo = new Repository();

        repo.addBranch(new Branch("dev"));

        assertEquals(List.of(new Branch("main"), new Branch("dev")), repo.getBranches());
        assertEquals(new Branch("main"), repo.getCurrentBranch());

    }

    @Test
    void addBranchRejectsDuplicates() throws DomainException {
        Repository repo = new Repository();
        repo.addBranch(new Branch("dev"));

        repo.setCurrentBranch(new Branch("dev"));

        assertEquals(new Branch("dev"), repo.getCurrentBranch());
    }

    @Test
    void setCurrentBranchRejectsAnUnknownBranchAndKeepsTheCurrentOne() throws DomainException {
        Repository repo = new Repository();

        DomainException e = assertThrows(DomainException.class, () -> repo.setCurrentBranch(new Branch("dev")));
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, e.getMessageKey());
        assertEquals(new Branch("main"), repo.getCurrentBranch());
    }


}