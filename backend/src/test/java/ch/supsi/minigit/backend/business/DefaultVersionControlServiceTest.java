package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultVersionControlServiceTest {

    private static final Instant NOW = Instant.parse("2026-10-21T09:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private static RepositoryService repositoryWithMain() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        repositories.createRepository();
        return repositories;
    }

    private static List<String> fileNames(RepositoryService repositories) throws DomainException {
        return repositories.requireCurrentRepository().getCurrentBranch().getFiles().stream()
                .map(TextFile::getName)
                .toList();
    }

    private static TextFile file(RepositoryService repositories, String name) throws DomainException {
        return repositories.requireCurrentRepository().getCurrentBranch().findFile(name).orElseThrow();
    }

    @Test
    void commitRejectsTheOperationWhenNoRepositoryIsActive() {
        VersionControlService service = new DefaultVersionControlService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, () -> service.commit("msg", List.of("a.txt")));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void commitRecordsTheCommitOnTheCurrentBranchWithTheDateOfTheClock() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("a.txt", "b.txt"));

        service.commit("first", List.of("a.txt"));

        List<Commit> history = repositories.requireCurrentRepository().getCurrentBranch().getHistory();
        assertEquals(1, history.size());
        assertEquals("first", history.getFirst().getMessage());
        assertEquals(NOW, history.getFirst().getTimestamp());
        assertEquals(NOW, file(repositories, "a.txt").getLastCommitDate().orElseThrow());
        assertTrue(file(repositories, "b.txt").getLastCommitDate().isEmpty());
    }

    @Test
    void commitCommitsTheSavedVersionOfTheFile() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("a.txt"));
        file(repositories, "a.txt").setContent("saved");

        service.commit("first", List.of("a.txt"));

        assertEquals("saved", file(repositories, "a.txt").getCommittedContent().orElseThrow());
        assertEquals(FileState.UNCHANGED, file(repositories, "a.txt").getState());
    }

    @Test
    void commitPropagatesTheDomainErrorsAndChangesNothing() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class,
                () -> service.commit("msg", List.of("a.txt", "missing.txt")));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
        assertTrue(repositories.requireCurrentRepository().getCurrentBranch().getHistory().isEmpty());
        assertTrue(file(repositories, "a.txt").getLastCommitDate().isEmpty());
    }

    @Test
    void branchStatusRejectsTheOperationWhenNoRepositoryIsActive() {
        VersionControlService service = new DefaultVersionControlService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, service::branchStatus);

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void aNewRepositoryHasNothingToCommit() throws DomainException {
        assertEquals(List.of(), new DefaultVersionControlService(repositoryWithMain()).branchStatus());
    }

    @Test
    void branchStatusFollowsAddSaveCommitAndRemove() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("a.txt", "b.txt", "c.txt"));
        service.commit("first", List.of("a.txt", "b.txt"));
        files.saveFile("b.txt", "changed");
        files.removeFiles(List.of("a.txt"));

        assertEquals(List.of(
                new FileStatus("b.txt", FileState.MODIFIED),
                new FileStatus("c.txt", FileState.NEW),
                new FileStatus("a.txt", FileState.REMOVED)), service.branchStatus());
    }

    @Test
    void afterCommittingEverythingThereIsNothingToCommit() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("a.txt", "b.txt"));
        service.commit("first", List.of("a.txt", "b.txt"));
        files.removeFiles(List.of("a.txt"));

        service.commit("remove a", List.of("a.txt"));

        assertEquals(List.of(), service.branchStatus());
    }

    @Test
    void createBranchRejectsTheOperationWhenNoRepositoryIsActive() {
        VersionControlService service = new DefaultVersionControlService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, () -> service.createBranch("dev"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void createBranchDelegatesToRepositoryAndUpdatesCurrentBranch() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("a.txt"));
        service.commit("init", List.of("a.txt"));

        service.createBranch("dev");

        Repository repo = repositories.requireCurrentRepository();
        assertEquals(new Branch("dev"), repo.getCurrentBranch());
        assertEquals(List.of(new Branch("main"), new Branch("dev")), repo.getBranches());
        assertTrue(repo.getCurrentBranch().containsFile("a.txt"));
        assertEquals(1, repo.getCurrentBranch().getHistory().size());
    }

    @Test
    void createBranchPropagatesDuplicateBranchError() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);

        DomainException e = assertThrows(DomainException.class, () -> service.createBranch("main"));

        assertEquals(Repository.DUPLICATE_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(new Branch("main"), repositories.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void createBranchPropagatesUncommittedChangesError() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("new.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.createBranch("dev"));

        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(new Branch("main"), repositories.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void createBranchPropagatesInvalidNameError() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);

        DomainException e = assertThrows(DomainException.class, () -> service.createBranch("invalid name"));

        assertEquals("error.name.invalid", e.getMessageKey());
        assertEquals(new Branch("main"), repositories.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void deleteBranchRemovesTheBranchFromTheCurrentRepository() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        service.createBranch("dev");
        Repository repository = repositories.requireCurrentRepository();
        repository.setCurrentBranch(repository.getBranches().get(0));

        service.deleteBranch("dev");

        assertEquals(List.of("main"), repository.getBranches().stream().map(Branch::getName).toList());
    }

    @Test
    void checkoutWithoutARepositoryIsRejected() {
        VersionControlService service = new DefaultVersionControlService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, () -> service.checkout("dev"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void checkoutDelegatesToRepositoryAndUpdatesCurrentBranch() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        service.createBranch("dev");

        service.checkout("main");

        assertEquals(new Branch("main"), repositories.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void checkoutPropagatesTheUnknownBranchAndUncommittedChangesErrors() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        service.createBranch("dev");
        files.addFiles(List.of("new.txt"));

        DomainException uncommitted = assertThrows(DomainException.class, () -> service.checkout("main"));
        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, uncommitted.getMessageKey());
        DomainException unknown = assertThrows(DomainException.class, () -> service.checkout("nope"));
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, unknown.getMessageKey());
        assertEquals(new Branch("dev"), repositories.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void deleteBranchWithoutARepositoryIsRejected() {
        VersionControlService service = new DefaultVersionControlService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, () -> service.deleteBranch("dev"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void committedRemovedFileIsHiddenFromListReadAndSaveBeforeAndAfterCommit() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("a.txt", "b.txt"));
        service.commit("initial", List.of("a.txt", "b.txt"));

        files.removeFiles(List.of("a.txt"));

        // 1. Hidden before committing the removal
        assertEquals(List.of("b.txt"), fileNames(repositories));
        assertThrows(DomainException.class, () -> files.listFiles(List.of("a.txt")));
        assertThrows(DomainException.class, () -> files.readFile("a.txt"));
        assertThrows(DomainException.class, () -> files.saveFile("a.txt", "new content"));

        // Commit the removal
        service.commit("remove a", List.of("a.txt"));

        // 2. Hidden after committing the removal
        assertEquals(List.of("b.txt"), fileNames(repositories));
        assertThrows(DomainException.class, () -> files.listFiles(List.of("a.txt")));
        assertThrows(DomainException.class, () -> files.readFile("a.txt"));
        assertThrows(DomainException.class, () -> files.saveFile("a.txt", "new content"));
    }

    @Test
    void listBranchesRejectsTheOperationWhenNoRepositoryIsActive() {
        VersionControlService service = new DefaultVersionControlService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, service::listBranches);

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void listBranchesReturnsTheNamesInCreationOrder() throws DomainException {
        VersionControlService service = new DefaultVersionControlService(repositoryWithMain(), CLOCK);

        assertEquals(List.of("main"), service.listBranches());

        service.createBranch("dev");

        assertEquals(List.of("main", "dev"), service.listBranches());
    }

    @Test
    void currentBranchNameRejectsTheOperationWhenNoRepositoryIsActive() {
        VersionControlService service = new DefaultVersionControlService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, service::currentBranchName);

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void currentBranchNameFollowsCreateBranchAndCheckout() throws DomainException {
        VersionControlService service = new DefaultVersionControlService(repositoryWithMain(), CLOCK);
        assertEquals("main", service.currentBranchName());

        service.createBranch("dev");
        assertEquals("dev", service.currentBranchName());

        service.checkout("main");
        assertEquals("main", service.currentBranchName());
    }

    @Test
    void mergeWithoutARepositoryIsRejected() {
        VersionControlService service = new DefaultVersionControlService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, () -> service.merge("dev"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void mergeDelegatesToRepositoryAndRecordsCommitOnCurrentBranch() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);

        files.addFiles(List.of("a.txt"));
        service.commit("init", List.of("a.txt"));

        service.createBranch("dev");
        files.addFiles(List.of("b.txt"));
        service.commit("dev commit", List.of("b.txt"));

        service.checkout("main");
        service.merge("dev");

        Repository repo = repositories.requireCurrentRepository();
        assertEquals("main", repo.getCurrentBranch().getName());
        assertTrue(repo.getCurrentBranch().containsFile("b.txt"));
        List<Commit> history = repo.getCurrentBranch().getHistory();
        assertEquals(2, history.size());
        assertEquals("Merge branch dev", history.get(1).getMessage());
        assertEquals(NOW, history.get(1).getTimestamp());
    }

    @Test
    void mergePropagatesDomainErrors() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);

        files.addFiles(List.of("a.txt"));
        service.commit("init", List.of("a.txt"));
        service.createBranch("dev");
        service.checkout("main");

        // Same branch error
        DomainException sameBranch = assertThrows(DomainException.class, () -> service.merge("main"));
        assertEquals(Branch.MERGE_SAME_BRANCH_KEY, sameBranch.getMessageKey());

        // Unknown branch error
        DomainException unknownBranch = assertThrows(DomainException.class, () -> service.merge("unknown"));
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, unknownBranch.getMessageKey());

        // Uncommitted changes error
        files.addFiles(List.of("dirty.txt"));
        DomainException uncommitted = assertThrows(DomainException.class, () -> service.merge("dev"));
        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, uncommitted.getMessageKey());
    }

    @Test
    void commitsAndBranchesLeaveUnsavedChanges() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService files = new DefaultFileService(repositories, CLOCK);
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        files.addFiles(List.of("a.txt"));

        repositories.markSaved();
        service.commit("first", List.of("a.txt"));
        assertTrue(repositories.hasUnsavedChanges());

        repositories.markSaved();
        service.createBranch("dev");
        assertTrue(repositories.hasUnsavedChanges());

        repositories.markSaved();
        service.checkout("main");
        assertTrue(repositories.hasUnsavedChanges());
    }

    @Test
    void queriesLeaveTheRepositorySaved() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        VersionControlService service = new DefaultVersionControlService(repositories, CLOCK);
        repositories.markSaved();

        service.listBranches();
        service.branchStatus();
        service.currentBranchName();

        assertFalse(repositories.hasUnsavedChanges());
    }
}
