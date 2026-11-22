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

    @Test
    void createBranchCreatesNewBranchFromCurrentAndSwitchesToIt() throws DomainException {
        Repository repo = new Repository();
        TextFile file = new TextFile("README.md");
        file.setContent("hello");
        repo.getCurrentBranch().addFile(file);
        repo.getCurrentBranch().commit("initial", List.of("README.md"), java.time.Instant.now());

        Branch dev = repo.createBranch("dev");

        assertSame(dev, repo.getCurrentBranch());
        assertEquals(new Branch("dev"), repo.getCurrentBranch());
        assertEquals(List.of(new Branch("main"), new Branch("dev")), repo.getBranches());
        assertTrue(dev.containsFile("README.md"));
        assertEquals("hello", dev.findFile("README.md").orElseThrow().getContent());
        assertEquals(1, dev.getHistory().size());
    }

    @Test
    void createBranchDeepCopiesFilesFromCurrentBranch() throws DomainException {
        Repository repo = new Repository();
        TextFile file = new TextFile("README.md");
        file.setContent("original");
        repo.getCurrentBranch().addFile(file);
        repo.getCurrentBranch().commit("initial", List.of("README.md"), java.time.Instant.now());

        Branch dev = repo.createBranch("dev");
        TextFile devFile = dev.findFile("README.md").orElseThrow();
        TextFile mainFile = repo.getBranches().get(0).findFile("README.md").orElseThrow();

        assertNotSame(mainFile, devFile);
        devFile.setContent("modified in dev");
        assertEquals("original", mainFile.getContent());
        assertEquals("modified in dev", devFile.getContent());
    }

    @Test
    void createBranchRejectsBlankOrInvalidName() throws DomainException {
        Repository repo = new Repository();

        for (String invalid : new String[]{null, "", " "}) {
            DomainException e = assertThrows(DomainException.class, () -> repo.createBranch(invalid));
            assertEquals(Names.BLANK_NAME_KEY, e.getMessageKey());
        }

        for (String invalid : new String[]{"a b", "feature/x", "a:b", ".."}) {
            DomainException e = assertThrows(DomainException.class, () -> repo.createBranch(invalid));
            assertEquals(Names.INVALID_NAME_KEY, e.getMessageKey());
        }

        assertEquals(new Branch("main"), repo.getCurrentBranch());
        assertEquals(List.of(new Branch("main")), repo.getBranches());
    }

    @Test
    void createBranchRejectsDuplicateNameWithMain() throws DomainException {
        Repository repo = new Repository();

        DomainException e = assertThrows(DomainException.class, () -> repo.createBranch("main"));

        assertEquals(Repository.DUPLICATE_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(new Branch("main"), repo.getCurrentBranch());
        assertEquals(List.of(new Branch("main")), repo.getBranches());
    }

    @Test
    void createBranchRejectsDuplicateNameWithExistingBranch() throws DomainException {
        Repository repo = new Repository();
        repo.createBranch("dev");

        DomainException e = assertThrows(DomainException.class, () -> repo.createBranch("dev"));

        assertEquals(Repository.DUPLICATE_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("dev"), e.getParameters());
        assertEquals(new Branch("dev"), repo.getCurrentBranch());
    }

    @Test
    void checkoutSwitchesToAnExistingBranch() throws DomainException {
        Repository repo = new Repository();
        repo.createBranch("dev");

        repo.checkout("main");

        assertEquals(new Branch("main"), repo.getCurrentBranch());
        assertEquals(List.of(new Branch("main"), new Branch("dev")), repo.getBranches());
    }

    @Test
    void checkoutOfAnUnknownBranchIsRefusedAndKeepsTheCurrentBranch() throws DomainException {
        Repository repo = new Repository();

        DomainException e = assertThrows(DomainException.class, () -> repo.checkout("nope"));

        assertEquals(Repository.UNKNOWN_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("nope"), e.getParameters());
        assertEquals(new Branch("main"), repo.getCurrentBranch());
    }

    @Test
    void checkoutAbortsWhenCurrentBranchHasChangesToCommit() throws DomainException {
        Repository repo = new Repository();
        repo.createBranch("dev");
        repo.getCurrentBranch().addFile(new TextFile("new.txt"));

        DomainException e = assertThrows(DomainException.class, () -> repo.checkout("main"));

        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, e.getMessageKey());
        assertEquals(List.of("dev"), e.getParameters());
        assertEquals(new Branch("dev"), repo.getCurrentBranch());
    }

    @Test
    void checkoutOfAnUnknownBranchWinsOverUncommittedChanges() throws DomainException {
        Repository repo = new Repository();
        repo.getCurrentBranch().addFile(new TextFile("new.txt"));

        DomainException e = assertThrows(DomainException.class, () -> repo.checkout("nope"));

        assertEquals(Repository.UNKNOWN_BRANCH_KEY, e.getMessageKey());
    }

    @Test
    void createBranchAbortsWhenCurrentBranchHasNewFile() throws DomainException {
        Repository repo = new Repository();
        repo.getCurrentBranch().addFile(new TextFile("new.txt"));

        DomainException e = assertThrows(DomainException.class, () -> repo.createBranch("dev"));

        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(new Branch("main"), repo.getCurrentBranch());
        assertEquals(List.of(new Branch("main")), repo.getBranches());
    }

    @Test
    void createBranchAbortsWhenCurrentBranchHasModifiedFile() throws DomainException {
        Repository repo = new Repository();
        TextFile file = new TextFile("a.txt");
        file.setContent("initial");
        repo.getCurrentBranch().addFile(file);
        repo.getCurrentBranch().commit("init", List.of("a.txt"), java.time.Instant.now());

        file.setContent("changed");

        DomainException e = assertThrows(DomainException.class, () -> repo.createBranch("dev"));

        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(new Branch("main"), repo.getCurrentBranch());
    }

    @Test
    void createBranchAbortsWhenCurrentBranchHasRemovedFile() throws DomainException {
        Repository repo = new Repository();
        TextFile file = new TextFile("a.txt");
        file.setContent("initial");
        repo.getCurrentBranch().addFile(file);
        repo.getCurrentBranch().commit("init", List.of("a.txt"), java.time.Instant.now());

        repo.getCurrentBranch().removeFile("a.txt");

        DomainException e = assertThrows(DomainException.class, () -> repo.createBranch("dev"));

        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(new Branch("main"), repo.getCurrentBranch());
    }

    @Test
    void createBranchSucceedsAfterPendingChangesAreCommitted() throws DomainException {
        Repository repo = new Repository();
        TextFile file = new TextFile("a.txt");
        file.setContent("initial");
        repo.getCurrentBranch().addFile(file);
        repo.getCurrentBranch().commit("init", List.of("a.txt"), java.time.Instant.now());

        Branch dev = repo.createBranch("dev");

        assertEquals(new Branch("dev"), repo.getCurrentBranch());
        assertEquals(List.of(new Branch("main"), new Branch("dev")), repo.getBranches());
    }


    @Test
    void deleteBranchRemovesAnotherBranch() throws DomainException {
        Repository repository = new Repository();
        repository.createBranch("dev");
        repository.setCurrentBranch(repository.getBranches().get(0));

        repository.deleteBranch("dev");

        assertEquals(List.of("main"), repository.getBranches().stream().map(Branch::getName).toList());
        assertEquals("main", repository.getCurrentBranch().getName());
    }

    @Test
    void deleteBranchRejectsTheMainBranch() throws DomainException {
        Repository repository = new Repository();
        repository.createBranch("dev");

        DomainException e = assertThrows(DomainException.class, () -> repository.deleteBranch("main"));

        assertEquals(Repository.DELETE_MAIN_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(2, repository.getBranches().size());
    }

    @Test
    void deleteBranchRejectsTheCurrentBranch() throws DomainException {
        Repository repository = new Repository();
        repository.createBranch("dev");

        DomainException e = assertThrows(DomainException.class, () -> repository.deleteBranch("dev"));

        assertEquals(Repository.DELETE_CURRENT_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("dev"), e.getParameters());
        assertEquals(2, repository.getBranches().size());
    }

    @Test
    void deleteBranchRejectsAnUnknownBranch() throws DomainException {
        Repository repository = new Repository();

        DomainException e = assertThrows(DomainException.class, () -> repository.deleteBranch("dev"));

        assertEquals(Repository.UNKNOWN_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("dev"), e.getParameters());
        assertEquals(1, repository.getBranches().size());
    }
}