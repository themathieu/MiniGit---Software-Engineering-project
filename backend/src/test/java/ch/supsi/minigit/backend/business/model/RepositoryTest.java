package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Test
    void newRepositoryHasNameAndMainAsOnlyAndCurrentBranch() throws DomainException {
        Repository repo = new Repository("project");

        assertEquals("project", repo.getName());
        assertEquals(List.of(new Branch("main")), repo.getBranches());
        assertEquals(new Branch("main"), repo.getCurrentBranch());

    }

    @Test
    void constructorRejectsBlankName() {
        DomainException e = assertThrows(DomainException.class, () -> new Repository(" "));
        assertEquals(Names.BLANK_NAME_KEY, e.getMessageKey());
    }

    @Test
    void getBranchesIsNotModifiableFromOutside() throws DomainException {
        Repository repo = new Repository("project");
        List<Branch> branches = repo.getBranches();

        assertThrows(UnsupportedOperationException.class, () -> branches.add(new Branch("dev")));
    }

    @Test
    void addBranchAppendsTheBranchWithoutChangingTheCurrentOne() throws DomainException {
        Repository repo = new Repository("project");

        repo.addBranch(new Branch("dev"));

        assertEquals(List.of(new Branch("main"), new Branch("dev")), repo.getBranches());
        assertEquals(new Branch("main"), repo.getCurrentBranch());

    }

    @Test
    void addBranchRejectsDuplicates() throws DomainException {
        Repository repo = new Repository("project");
        repo.addBranch(new Branch("dev"));

        repo.setCurrentBranch(new Branch("dev"));

        assertEquals(new Branch("dev"), repo.getCurrentBranch());
    }

    @Test
    void setCurrentBranchRejectsAnUnknownBranchAndKeepsTheCurrentOne() throws DomainException {
        Repository repo = new Repository("project");

        DomainException e = assertThrows(DomainException.class, () -> repo.setCurrentBranch(new Branch("dev")));
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, e.getMessageKey());
        assertEquals(new Branch("main"), repo.getCurrentBranch());
    }

    @Test
    void constructorRejectsNamesWithIllegalCharacters() {
        for (String invalid : new String[]{"a b", "a/b", "a\\b", "a:b", "a*b", "a?b", "a\"b", "a<b", "a>b", "a|b", "a\tb", ".", ".."}) {
            DomainException e = assertThrows(DomainException.class, () -> new Repository(invalid));
            assertEquals(Names.INVALID_NAME_KEY, e.getMessageKey());
            assertEquals(List.of(invalid), e.getParameters());
        }
    }

    @Test
    void constructorAcceptsNamesWithLettersDigitsDotUnderscoreAndDash() throws DomainException {
        for (String valid : new String[]{"project", "my-repo_2", "repo.v1", "pablè", ".supsi"}) {
            assertEquals(valid, new Repository(valid).getName());
        }
    }

}