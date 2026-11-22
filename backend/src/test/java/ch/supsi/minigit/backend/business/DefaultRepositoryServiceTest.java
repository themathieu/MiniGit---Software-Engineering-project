package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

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


    private static final Instant NOW = Instant.parse("2026-10-21T09:00:00Z");

    private static RepositoryService serviceWithRepository() throws DomainException {
        RepositoryService service = new DefaultRepositoryService(Clock.fixed(NOW, ZoneOffset.UTC));
        service.createRepository();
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

    @Test
    void removeFilesRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class,
                () -> service.removeFiles(List.of("README.md")));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void removeFilesRemovesSeveralFilesFromTheCurrentBranch() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt", "b.txt", "c.txt"));

        service.removeFiles(List.of("a.txt", "c.txt"));

        assertEquals(List.of("b.txt"), fileNames(service));
    }

    @Test
    void removeFilesRejectsAnUnknownFileAndRemovesNothing() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt", "b.txt"));

        DomainException e = assertThrows(DomainException.class,
                () -> service.removeFiles(List.of("a.txt", "missing.txt")));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
        assertEquals(List.of("a.txt", "b.txt"), fileNames(service));
    }

    @Test
    void removeFilesWithAnEmptyListChangesNothing() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        service.removeFiles(List.of());

        assertEquals(List.of("a.txt"), fileNames(service));
    }


    private static TextFile file(RepositoryService service, String name) throws DomainException {
        return service.requireCurrentRepository().getCurrentBranch().findFile(name).orElseThrow();
    }

    private static List<String> names(List<TextFile> files) {
        return files.stream().map(TextFile::getName).toList();
    }

    @Test
    void listFilesRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, service::listFiles);

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void listFilesOfAnEmptyBranchIsEmpty() throws DomainException {
        RepositoryService service = serviceWithRepository();

        assertEquals(List.of(), service.listFiles());
    }

    @Test
    void listFilesReturnsAllTheFilesInTheOrderOfTheWorkingSet() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("b.txt", "a.txt", "c.txt"));

        assertEquals(List.of("b.txt", "a.txt", "c.txt"), names(service.listFiles()));
    }

    @Test
    void listFilesExposesTheStateOfEachFile() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("new.txt", "modified.txt", "unchanged.txt"));
        file(service, "modified.txt").markCommitted(NOW);
        file(service, "modified.txt").setContent("changed");
        file(service, "unchanged.txt").markCommitted(NOW);

        List<FileState> states = service.listFiles().stream().map(TextFile::getState).toList();

        assertEquals(List.of(FileState.NEW, FileState.MODIFIED, FileState.UNCHANGED), states);
    }

    @Test
    void listFilesFiltersByNameKeepingTheOrderOfTheWorkingSet() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt", "b.txt", "c.txt"));

        List<TextFile> files = service.listFiles(List.of("c.txt", "a.txt"));

        assertEquals(List.of("a.txt", "c.txt"), names(files));
    }

    @Test
    void aNameRequestedTwiceIsListedOnce() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt", "b.txt"));

        assertEquals(List.of("a.txt"), names(service.listFiles(List.of("a.txt", "a.txt"))));
    }

    @Test
    void listFilesRejectsAnUnknownFile() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class,
                () -> service.listFiles(List.of("a.txt", "missing.txt")));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
    }

    @Test
    void theReturnedListIsASnapshotThatCannotBeModified() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        List<TextFile> files = service.listFiles();
        service.addFiles(List.of("b.txt"));

        assertEquals(List.of("a.txt"), names(files));
        assertThrows(UnsupportedOperationException.class, () -> files.add(file(service, "b.txt")));
    }

    @Test
    void readFileRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.readFile("a.txt"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void readFileReturnsAnEmptyContentForANewFile() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        assertEquals("", service.readFile("a.txt"));
    }

    @Test
    void readFileReturnsTheSavedContent() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt", "b.txt"));
        file(service, "a.txt").setContent("hello");

        assertEquals("hello", service.readFile("a.txt"));
        assertEquals("", service.readFile("b.txt"));
    }

    @Test
    void readFileReturnsTheSavedContentNotTheCommittedOne() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));
        TextFile file = file(service, "a.txt");
        file.setContent("committed");
        file.markCommitted(NOW);
        file.setContent("saved");

        assertEquals("saved", service.readFile("a.txt"));
    }

    @Test
    void readFileRejectsAnUnknownFile() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.readFile("missing.txt"));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
    }

    @Test
    void readFileRejectsARemovedFile() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));
        service.removeFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.readFile("a.txt"));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
    }

    @Test
    void readFileRejectsANullName() throws DomainException {
        RepositoryService service = serviceWithRepository();

        assertThrows(NullPointerException.class, () -> service.readFile(null));
    }

    @Test
    void saveFileRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.saveFile("a.txt", "content"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void saveFileRejectsANullName() throws DomainException {
        RepositoryService service = serviceWithRepository();

        assertThrows(NullPointerException.class, () -> service.saveFile(null, "content"));
    }

    @Test
    void saveFileRejectsANullContent() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        assertThrows(NullPointerException.class, () -> service.saveFile("a.txt", null));
    }

    @Test
    void saveFileRejectsAnUnknownFile() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.saveFile("missing.txt", "content"));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
    }

    @Test
    void saveFileRejectsARemovedFile() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));
        service.removeFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.saveFile("a.txt", "content"));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("a.txt"), e.getParameters());
    }

    @Test
    void saveFileUpdatesTheWholeContent() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        service.saveFile("a.txt", "first version");
        assertEquals("first version", service.readFile("a.txt"));

        service.saveFile("a.txt", "second completely new version");
        assertEquals("second completely new version", service.readFile("a.txt"));
    }

    @Test
    void saveFilePreservesTheCommittedVersionAndMarksTheFileAsModified() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));
        TextFile file = file(service, "a.txt");
        file.setContent("initial content");
        file.markCommitted(NOW);

        assertEquals(Optional.of("initial content"), file.getCommittedContent());
        assertEquals(FileState.UNCHANGED, file.getState());

        service.saveFile("a.txt", "modified content");

        assertEquals("modified content", file.getContent());
        assertEquals(Optional.of("initial content"), file.getCommittedContent());
        assertEquals(FileState.MODIFIED, file.getState());
    }

    @Test
    void saveFileUpdatesTheModificationDate() throws DomainException {
        AtomicReference<Instant> currentInstant = new AtomicReference<>(Instant.parse("2026-10-21T09:00:00Z"));
        Clock clock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return currentInstant.get();
            }
        };

        RepositoryService service = new DefaultRepositoryService(clock);
        service.createRepository();
        service.addFiles(List.of("a.txt"));

        assertEquals(Instant.parse("2026-10-21T09:00:00Z"), file(service, "a.txt").getLastModified());

        Instant later = Instant.parse("2026-10-21T10:30:00Z");
        currentInstant.set(later);

        service.saveFile("a.txt", "updated content");

        assertEquals("updated content", service.readFile("a.txt"));
        assertEquals(later, file(service, "a.txt").getLastModified());
    }

    @Test
    void commitRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.commit("msg", List.of("a.txt")));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void commitRecordsTheCommitOnTheCurrentBranchWithTheDateOfTheClock() throws DomainException {
        RepositoryService service = new DefaultRepositoryService(Clock.fixed(NOW, ZoneOffset.UTC));
        service.createRepository();
        service.addFiles(List.of("a.txt", "b.txt"));

        service.commit("first", List.of("a.txt"));

        List<Commit> history = service.requireCurrentRepository().getCurrentBranch().getHistory();
        assertEquals(1, history.size());
        assertEquals("first", history.getFirst().getMessage());
        assertEquals(NOW, history.getFirst().getTimestamp());
        assertEquals(NOW, file(service, "a.txt").getLastCommitDate().orElseThrow());
        assertTrue(file(service, "b.txt").getLastCommitDate().isEmpty());
    }

    @Test
    void commitCommitsTheSavedVersionOfTheFile() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));
        file(service, "a.txt").setContent("saved");

        service.commit("first", List.of("a.txt"));

        assertEquals("saved", file(service, "a.txt").getCommittedContent().orElseThrow());
        assertEquals(FileState.UNCHANGED, file(service, "a.txt").getState());
    }

    @Test
    void commitPropagatesTheDomainErrorsAndChangesNothing() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class,
                () -> service.commit("msg", List.of("a.txt", "missing.txt")));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
        assertTrue(service.requireCurrentRepository().getCurrentBranch().getHistory().isEmpty());
        assertTrue(file(service, "a.txt").getLastCommitDate().isEmpty());
    }


    @Test
    void branchStatusRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, service::branchStatus);

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void aNewRepositoryHasNothingToCommit() throws DomainException {
        assertEquals(List.of(), serviceWithRepository().branchStatus());
    }

    @Test
    void branchStatusFollowsAddSaveCommitAndRemove() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt", "b.txt", "c.txt"));
        service.commit("first", List.of("a.txt", "b.txt"));
        service.saveFile("b.txt", "changed");
        service.removeFiles(List.of("a.txt"));

        assertEquals(List.of(
                new FileStatus("b.txt", FileState.MODIFIED),
                new FileStatus("c.txt", FileState.NEW),
                new FileStatus("a.txt", FileState.REMOVED)), service.branchStatus());
    }

    @Test
    void afterCommittingEverythingThereIsNothingToCommit() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt", "b.txt"));
        service.commit("first", List.of("a.txt", "b.txt"));
        service.removeFiles(List.of("a.txt"));

        service.commit("remove a", List.of("a.txt"));

        assertEquals(List.of(), service.branchStatus());
    }

    @Test
    void createBranchRejectsTheOperationWhenNoRepositoryIsActive() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.createBranch("dev"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void createBranchDelegatesToRepositoryAndUpdatesCurrentBranch() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt"));
        service.commit("init", List.of("a.txt"));

        service.createBranch("dev");

        Repository repo = service.requireCurrentRepository();
        assertEquals(new Branch("dev"), repo.getCurrentBranch());
        assertEquals(List.of(new Branch("main"), new Branch("dev")), repo.getBranches());
        assertTrue(repo.getCurrentBranch().containsFile("a.txt"));
        assertEquals(1, repo.getCurrentBranch().getHistory().size());
    }

    @Test
    void createBranchPropagatesDuplicateBranchError() throws DomainException {
        RepositoryService service = serviceWithRepository();

        DomainException e = assertThrows(DomainException.class, () -> service.createBranch("main"));

        assertEquals(Repository.DUPLICATE_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(new Branch("main"), service.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void createBranchPropagatesUncommittedChangesError() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("new.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.createBranch("dev"));

        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
        assertEquals(new Branch("main"), service.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void createBranchPropagatesInvalidNameError() throws DomainException {
        RepositoryService service = serviceWithRepository();

        DomainException e = assertThrows(DomainException.class, () -> service.createBranch("invalid name"));

        assertEquals("error.name.invalid", e.getMessageKey());
        assertEquals(new Branch("main"), service.requireCurrentRepository().getCurrentBranch());
    }


    @Test
    void deleteBranchRemovesTheBranchFromTheCurrentRepository() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.createBranch("dev");
        Repository repository = service.requireCurrentRepository();
        repository.setCurrentBranch(repository.getBranches().get(0));

        service.deleteBranch("dev");

        assertEquals(List.of("main"), repository.getBranches().stream().map(Branch::getName).toList());
    }

    @Test
    void checkoutWithoutARepositoryIsRejected() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.checkout("dev"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void checkoutDelegatesToRepositoryAndUpdatesCurrentBranch() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.createBranch("dev");

        service.checkout("main");

        assertEquals(new Branch("main"), service.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void checkoutPropagatesTheUnknownBranchAndUncommittedChangesErrors() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.createBranch("dev");
        service.addFiles(List.of("new.txt"));

        DomainException uncommitted = assertThrows(DomainException.class, () -> service.checkout("main"));
        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, uncommitted.getMessageKey());
        DomainException unknown = assertThrows(DomainException.class, () -> service.checkout("nope"));
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, unknown.getMessageKey());
        assertEquals(new Branch("dev"), service.requireCurrentRepository().getCurrentBranch());
    }

    @Test
    void deleteBranchWithoutARepositoryIsRejected() {
        RepositoryService service = new DefaultRepositoryService();

        DomainException e = assertThrows(DomainException.class, () -> service.deleteBranch("dev"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void committedRemovedFileIsHiddenFromListReadAndSaveBeforeAndAfterCommit() throws DomainException {
        RepositoryService service = serviceWithRepository();
        service.addFiles(List.of("a.txt", "b.txt"));
        service.commit("initial", List.of("a.txt", "b.txt"));

        service.removeFiles(List.of("a.txt"));

        // 1. Hidden before committing the removal
        assertEquals(List.of("b.txt"), fileNames(service));
        assertThrows(DomainException.class, () -> service.listFiles(List.of("a.txt")));
        assertThrows(DomainException.class, () -> service.readFile("a.txt"));
        assertThrows(DomainException.class, () -> service.saveFile("a.txt", "new content"));

        // Commit the removal
        service.commit("remove a", List.of("a.txt"));

        // 2. Hidden after committing the removal
        assertEquals(List.of("b.txt"), fileNames(service));
        assertThrows(DomainException.class, () -> service.listFiles(List.of("a.txt")));
        assertThrows(DomainException.class, () -> service.readFile("a.txt"));
        assertThrows(DomainException.class, () -> service.saveFile("a.txt", "new content"));
    }
}