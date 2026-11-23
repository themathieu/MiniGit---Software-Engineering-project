package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BranchTest {

    private static final Instant T0 = Instant.parse("2026-11-07T10:00:00Z");
    private static final Instant T1 = Instant.parse("2026-11-07T11:00:00Z");
    private static final Instant T2 = Instant.parse("2026-11-07T12:00:00Z");

    private static final Instant MERGE_TIME = Instant.parse("2026-11-07T13:00:00Z");

    private static Commit merge(Branch branch, Branch other) throws DomainException {
        return branch.merge(other, "merge", MERGE_TIME);
    }

    @Test
    void constructorKeepsTheName() throws Exception {
        assertEquals("dev", new Branch("dev").getName());
    }

    @Test
    void constructorRejectsNullBlankAndEmptyNames() {
        for (String invalid : new String[]{null, "", " "}) {
            DomainException e = assertThrows(DomainException.class, () -> new Branch(invalid));
            assertEquals(Names.BLANK_NAME_KEY, e.getMessageKey());
        }
    }

    @Test
    void branchesWithTheSameNameAreEqual() throws DomainException {
        assertEquals(new Branch("dev"), new Branch("dev"));
        assertEquals(new Branch("dev").hashCode(), new Branch("dev").hashCode());
        assertNotEquals(new Branch("dev"), new Branch("main"));
    }

    @Test
    void toStringIsTheName() throws DomainException {
        assertEquals("dev", new Branch("dev").toString());
    }

    @Test
    void constructorRejectsNamesWithIllegalCharacters() {
        for (String invalid : new String[]{"a b", "feature/x", "a:b", ".."}) {
            DomainException e = assertThrows(DomainException.class, () -> new Branch(invalid));
            assertEquals(Names.INVALID_NAME_KEY, e.getMessageKey());
        }
    }

    @Test
    void aNewBranchHasAnEmptyWorkingSet() throws DomainException {
        Branch branch = new Branch("dev");

        assertTrue(branch.getFiles().isEmpty());
        assertTrue(branch.findFile("README.md").isEmpty());
        assertFalse(branch.containsFile("README.md"));
    }

    @Test
    void theWorkingSetCannotBeModifiedFromOutside() throws DomainException {
        Branch branch = new Branch("dev");

        assertThrows(UnsupportedOperationException.class,
                () -> branch.getFiles().add(new TextFile("README.md")));
    }

    @Test
    void addFilePutsTheFileInTheWorkingSet() throws DomainException {
        Branch branch = new Branch("main");
        TextFile file = new TextFile("README.md");

        branch.addFile(file);

        assertTrue(branch.containsFile("README.md"));
        assertSame(file, branch.findFile("README.md").orElseThrow());
    }

    @Test
    void filesKeepTheirInsertionOrder() throws DomainException {
        Branch branch = new Branch("main");
        branch.addFile(new TextFile("b.txt"));
        branch.addFile(new TextFile("a.txt"));
        branch.addFile(new TextFile("c.txt"));

        assertEquals(java.util.List.of("b.txt", "a.txt", "c.txt"),
                branch.getFiles().stream().map(TextFile::getName).toList());
    }

    @Test
    void addFileRejectsADuplicateNameAndKeepsTheOriginalFile() throws DomainException {
        Branch branch = new Branch("main");
        TextFile original = new TextFile("README.md");
        original.setContent("original content");
        branch.addFile(original);

        DomainException e = assertThrows(DomainException.class, () -> branch.addFile(new TextFile("README.md")));

        assertEquals(Branch.DUPLICATE_FILE_KEY, e.getMessageKey());
        assertEquals(java.util.List.of("README.md"), e.getParameters());
        assertEquals(1, branch.getFiles().size());
        assertSame(original, branch.findFile("README.md").orElseThrow());
    }

    @Test
    void addFileRejectsNull() throws DomainException {
        Branch branch = new Branch("main");

        assertThrows(NullPointerException.class, () -> branch.addFile(null));
    }

    @Test
    void aNewBranchHasAnEmptyHistory() throws DomainException {
        Branch branch = new Branch("dev");

        assertTrue(branch.getHistory().isEmpty());
    }

    @Test
    void addCommitAppendsCommitsToTheHistoryInOrder() throws DomainException {
        Branch branch = new Branch("main");
        Commit c1 = new Commit("c1", "first", java.time.Instant.now(), java.util.List.of());
        Commit c2 = new Commit("c2", "second", java.time.Instant.now(), java.util.List.of());

        branch.addCommit(c1);
        branch.addCommit(c2);

        assertEquals(java.util.List.of(c1, c2), branch.getHistory());
    }

    @Test
    void theHistoryCannotBeModifiedFromOutside() throws DomainException {
        Branch branch = new Branch("main");
        Commit c1 = new Commit("c1", "first", java.time.Instant.now(), java.util.List.of());

        assertThrows(UnsupportedOperationException.class,
                () -> branch.getHistory().add(c1));
    }

    @Test
    void addCommitRejectsNull() throws DomainException {
        Branch branch = new Branch("main");

        assertThrows(NullPointerException.class, () -> branch.addCommit(null));
    }

    // a branch with the given files, each one saved with some content (state NEW)
    private static Branch branchWith(String... fileNames) throws DomainException {
        return branchNamedWith("main", fileNames);
    }

    private static Branch branchNamedWith(String name, String... fileNames) throws DomainException {
        Branch branch = new Branch(name);
        for (String fileName : fileNames) {
            TextFile file = new TextFile(fileName);
            file.setContent("content of " + fileName);
            branch.addFile(file);
        }
        return branch;
    }

    @Test
    void commitRecordsTheCommitInTheHistory() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt");

        Commit commit = branch.commit("first", List.of("a.txt", "b.txt"), T0);

        assertEquals(List.of(commit), branch.getHistory());
        assertFalse(commit.getId().isBlank());
        assertEquals("first", commit.getMessage());
        assertEquals(T0, commit.getTimestamp());
        assertEquals(List.of("a.txt", "b.txt"), commit.getFiles().stream().map(TextFile::getName).toList());
    }

    @Test
    void commitMarksEveryGivenFileWithTheCommitDateAndLeavesTheOthersAlone() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt", "c.txt");

        branch.commit("first", List.of("a.txt", "b.txt"), T0);

        for (String name : new String[]{"a.txt", "b.txt"}) {
            TextFile file = branch.findFile(name).orElseThrow();
            assertEquals(T0, file.getLastCommitDate().orElseThrow());
            assertEquals(FileState.UNCHANGED, file.getState());
            assertEquals("content of " + name, file.getCommittedContent().orElseThrow());
        }
        TextFile untouched = branch.findFile("c.txt").orElseThrow();
        assertTrue(untouched.getLastCommitDate().isEmpty());
        assertEquals(FileState.NEW, untouched.getState());
    }

    @Test
    void aNewEmptyFileCanBeCommitted() throws DomainException {
        Branch branch = new Branch("main");
        branch.addFile(new TextFile("empty.txt"));

        branch.commit("first", List.of("empty.txt"), T0);

        assertEquals(FileState.UNCHANGED, branch.findFile("empty.txt").orElseThrow().getState());
    }

    @Test
    void aModifiedFileCanBeCommittedAgainAndGetsTheNewDate() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("first", List.of("a.txt"), T0);
        TextFile file = branch.findFile("a.txt").orElseThrow();
        file.setContent("changed");
        assertEquals(FileState.MODIFIED, file.getState());

        Commit second = branch.commit("second", List.of("a.txt"), T1);

        assertEquals(2, branch.getHistory().size());
        assertEquals(second, branch.getHistory().get(1));
        assertEquals(T1, file.getLastCommitDate().orElseThrow());
        assertEquals("changed", file.getCommittedContent().orElseThrow());
    }

    @Test
    void aNameGivenTwiceIsCommittedOnce() throws DomainException {
        Branch branch = branchWith("a.txt");

        Commit commit = branch.commit("first", List.of("a.txt", "a.txt"), T0);

        assertEquals(1, commit.getFiles().size());
    }

    @Test
    void commitRejectsABlankMessageAndChangesNothing() throws DomainException {
        Branch branch = branchWith("a.txt");

        for (String blank : new String[]{"", " ", "\n\t"}) {
            DomainException e = assertThrows(DomainException.class, () -> branch.commit(blank, List.of("a.txt"), T0));
            assertEquals(Branch.BLANK_COMMIT_MESSAGE_KEY, e.getMessageKey());
        }
        assertTrue(branch.getHistory().isEmpty());
        assertEquals(FileState.NEW, branch.findFile("a.txt").orElseThrow().getState());
    }

    @Test
    void commitRejectsAnEmptyListOfFiles() throws DomainException {
        Branch branch = branchWith("a.txt");

        DomainException e = assertThrows(DomainException.class, () -> branch.commit("first", List.of(), T0));

        assertEquals(Branch.NO_FILES_TO_COMMIT_KEY, e.getMessageKey());
        assertTrue(branch.getHistory().isEmpty());
    }

    @Test
    void commitRejectsAnUnknownFileAndCommitsNoneOfTheOthers() throws DomainException {
        Branch branch = branchWith("a.txt");

        DomainException e = assertThrows(DomainException.class,
                () -> branch.commit("first", List.of("a.txt", "missing.txt"), T0));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
        assertTrue(branch.getHistory().isEmpty());
        assertEquals(FileState.NEW, branch.findFile("a.txt").orElseThrow().getState());
        assertTrue(branch.findFile("a.txt").orElseThrow().getLastCommitDate().isEmpty());
    }

    @Test
    void commitRejectsAFileWithNothingToCommitAndCommitsNoneOfTheOthers() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt");
        branch.commit("first", List.of("a.txt"), T0);

        DomainException e = assertThrows(DomainException.class,
                () -> branch.commit("second", List.of("b.txt", "a.txt"), T1));

        assertEquals(Branch.NOTHING_TO_COMMIT_KEY, e.getMessageKey());
        assertEquals(List.of("a.txt"), e.getParameters());
        assertEquals(1, branch.getHistory().size());
        assertEquals(FileState.NEW, branch.findFile("b.txt").orElseThrow().getState());
        assertTrue(branch.findFile("b.txt").orElseThrow().getLastCommitDate().isEmpty());
    }

    @Test
    void theFilesOfACommitKeepTheirCommitDate() throws DomainException {
        Branch branch = branchWith("a.txt");

        Commit commit = branch.commit("first", List.of("a.txt"), T0);

        assertEquals(T0, commit.getFiles().get(0).getLastCommitDate().orElseThrow());
    }

    @Test
    void commitRejectsNullArguments() throws DomainException {
        Branch branch = branchWith("a.txt");

        assertThrows(NullPointerException.class, () -> branch.commit(null, List.of("a.txt"), T0));
        assertThrows(NullPointerException.class, () -> branch.commit("first", null, T0));
        assertThrows(NullPointerException.class, () -> branch.commit("first", List.of("a.txt"), null));
    }


    private static FileStatus status(String fileName, FileState state) {
        return new FileStatus(fileName, state);
    }

    @Test
    void aNewBranchHasNothingToCommit() throws DomainException {
        assertEquals(List.of(), new Branch("main").status());
    }

    @Test
    void newFilesNeedACommit() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt");

        assertEquals(List.of(status("a.txt", FileState.NEW), status("b.txt", FileState.NEW)), branch.status());
    }

    @Test
    void committedFilesNeedNoCommit() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt");

        branch.commit("first", List.of("a.txt"), T0);

        assertEquals(List.of(status("b.txt", FileState.NEW)), branch.status());
    }

    @Test
    void aFileSavedAfterItsCommitIsModified() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("first", List.of("a.txt"), T0);

        branch.findFile("a.txt").orElseThrow().setContent("changed");

        assertEquals(List.of(status("a.txt", FileState.MODIFIED)), branch.status());
    }

    @Test
    void aFileSavedBackToItsCommittedContentNeedsNoCommit() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("first", List.of("a.txt"), T0);
        TextFile file = branch.findFile("a.txt").orElseThrow();
        file.setContent("changed");

        file.setContent("content of a.txt");

        assertEquals(List.of(), branch.status());
    }

    @Test
    void aCommittedFileThatIsRemovedNeedsACommit() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("first", List.of("a.txt"), T0);

        branch.removeFile("a.txt");

        assertEquals(List.of(status("a.txt", FileState.REMOVED)), branch.status());
    }

    @Test
    void aNeverCommittedFileThatIsRemovedSimplyDisappears() throws DomainException {
        Branch branch = branchWith("a.txt");

        branch.removeFile("a.txt");

        assertEquals(List.of(), branch.status());
    }

    @Test
    void theStatusListsNewAndModifiedFilesInOrderThenTheRemovedOnes() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt", "c.txt", "d.txt");
        branch.commit("first", List.of("a.txt", "b.txt", "c.txt"), T0);
        branch.removeFile("a.txt");
        branch.findFile("c.txt").orElseThrow().setContent("changed");

        assertEquals(List.of(
                status("c.txt", FileState.MODIFIED),
                status("d.txt", FileState.NEW),
                status("a.txt", FileState.REMOVED)), branch.status());
    }

    @Test
    void committingARemovedFileRecordsTheRemoval() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt");
        branch.commit("first", List.of("a.txt", "b.txt"), T0);
        branch.removeFile("a.txt");

        Commit commit = branch.commit("remove a", List.of("a.txt"), T1);

        assertEquals(List.of(), branch.status());
        assertTrue(commit.getFiles().isEmpty());
        assertEquals(2, branch.getHistory().size());
    }

    @Test
    void aRemovalCanBeCommittedTogetherWithOtherFiles() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt");
        branch.commit("first", List.of("a.txt", "b.txt"), T0);
        branch.removeFile("a.txt");
        branch.findFile("b.txt").orElseThrow().setContent("changed");

        Commit commit = branch.commit("second", List.of("a.txt", "b.txt"), T1);

        assertEquals(List.of(), branch.status());
        assertEquals(List.of("b.txt"), commit.getFiles().stream().map(TextFile::getName).toList());
    }

    @Test
    void aRemovalCannotBeCommittedTwice() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("first", List.of("a.txt"), T0);
        branch.removeFile("a.txt");
        branch.commit("remove a", List.of("a.txt"), T1);

        DomainException e = assertThrows(DomainException.class,
                () -> branch.commit("again", List.of("a.txt"), T1));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
    }

    @Test
    void aRejectedCommitKeepsTheRemovalPending() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("first", List.of("a.txt"), T0);
        branch.removeFile("a.txt");

        assertThrows(DomainException.class, () -> branch.commit("bad", List.of("a.txt", "missing.txt"), T1));

        assertEquals(List.of(status("a.txt", FileState.REMOVED)), branch.status());
    }

    @Test
    void aFileAddedAgainAfterItsRemovalIsNew() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("first", List.of("a.txt"), T0);
        branch.removeFile("a.txt");

        branch.addFile(new TextFile("a.txt"));

        assertEquals(List.of(status("a.txt", FileState.NEW)), branch.status());
    }

    @Test
    void theStatusCannotBeModifiedFromOutside() throws DomainException {
        Branch branch = branchWith("a.txt");

        assertThrows(UnsupportedOperationException.class,
                () -> branch.status().add(status("x.txt", FileState.NEW)));
    }

    @Test
    void constructorWithSourceBranchCopiesFilesAndHistory() throws DomainException {
        Branch source = branchWith("a.txt", "b.txt");
        source.commit("initial commit", List.of("a.txt", "b.txt"), T0);

        Branch branch = new Branch("feature", source);

        assertEquals("feature", branch.getName());
        assertEquals(2, branch.getFiles().size());
        assertTrue(branch.containsFile("a.txt"));
        assertTrue(branch.containsFile("b.txt"));
        assertEquals("content of a.txt", branch.findFile("a.txt").orElseThrow().getContent());
        assertEquals(source.getHistory(), branch.getHistory());
        assertFalse(branch.hasChangesToCommit());
    }

    @Test
    void constructorWithSourceBranchPerformsDeepCopyOfFiles() throws DomainException {
        Branch source = branchWith("a.txt");
        source.commit("initial commit", List.of("a.txt"), T0);

        Branch branch = new Branch("feature", source);
        TextFile copiedFile = branch.findFile("a.txt").orElseThrow();
        TextFile sourceFile = source.findFile("a.txt").orElseThrow();

        assertNotSame(sourceFile, copiedFile);

        copiedFile.setContent("modified in branch");
        assertEquals("content of a.txt", sourceFile.getContent());
        assertEquals("modified in branch", copiedFile.getContent());
    }

    @Test
    void constructorWithSourceBranchCopiesEmptyFilesAndHistoryWhenSourceIsEmpty() throws DomainException {
        Branch source = new Branch("empty");

        Branch branch = new Branch("feature", source);

        assertEquals("feature", branch.getName());
        assertTrue(branch.getFiles().isEmpty());
        assertTrue(branch.getHistory().isEmpty());
        assertFalse(branch.hasChangesToCommit());
    }

    @Test
    void constructorWithSourceBranchRejectsNullSource() {
        assertThrows(NullPointerException.class, () -> new Branch("feature", null));
    }

    @Test
    void constructorWithSourceBranchRejectsInvalidNames() throws DomainException {
        Branch source = new Branch("main");

        for (String invalid : new String[]{null, "", " "}) {
            DomainException e = assertThrows(DomainException.class, () -> new Branch(invalid, source));
            assertEquals(Names.BLANK_NAME_KEY, e.getMessageKey());
        }

        for (String invalid : new String[]{"a b", "feature/x", "a:b", ".."}) {
            DomainException e = assertThrows(DomainException.class, () -> new Branch(invalid, source));
            assertEquals(Names.INVALID_NAME_KEY, e.getMessageKey());
        }
    }

    @Test
    void hasChangesToCommitIsFalseWhenEmptyOrFullyCommitted() throws DomainException {
        Branch empty = new Branch("empty");
        assertFalse(empty.hasChangesToCommit());

        Branch committed = branchWith("a.txt");
        committed.commit("commit a", List.of("a.txt"), T0);
        assertFalse(committed.hasChangesToCommit());
    }

    @Test
    void hasChangesToCommitIsTrueWhenNewFilesExist() throws DomainException {
        Branch branch = branchWith("a.txt");
        assertTrue(branch.hasChangesToCommit());
    }

    @Test
    void hasChangesToCommitIsTrueWhenModifiedFilesExist() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("initial", List.of("a.txt"), T0);
        assertFalse(branch.hasChangesToCommit());

        branch.findFile("a.txt").orElseThrow().setContent("changed");
        assertTrue(branch.hasChangesToCommit());
    }

    @Test
    void hasChangesToCommitIsTrueWhenRemovedFilesExist() throws DomainException {
        Branch branch = branchWith("a.txt");
        branch.commit("initial", List.of("a.txt"), T0);
        assertFalse(branch.hasChangesToCommit());

        branch.removeFile("a.txt");
        assertTrue(branch.hasChangesToCommit());
    }

    @Test
    void hasChangesToCommitBecomesFalseAfterCommittingChanges() throws DomainException {
        Branch branch = branchWith("a.txt");
        assertTrue(branch.hasChangesToCommit());

        branch.commit("commit a", List.of("a.txt"), T0);
        assertFalse(branch.hasChangesToCommit());

        branch.findFile("a.txt").orElseThrow().setContent("updated");
        assertTrue(branch.hasChangesToCommit());

        branch.commit("commit update", List.of("a.txt"), T1);
        assertFalse(branch.hasChangesToCommit());
    }

    @Test
    void aCommittedFileThatIsRemovedStaysInBranchMarkedAsDeletedAndHiddenFromListAndContains() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt");
        branch.commit("initial", List.of("a.txt", "b.txt"), T0);

        branch.removeFile("a.txt");

        assertTrue(branch.findFile("a.txt").isPresent());
        TextFile deletedFile = branch.findFile("a.txt").orElseThrow();
        assertTrue(deletedFile.isDeleted());
        assertTrue(deletedFile.getDeletionDate().isEmpty());
        assertTrue(branch.findDeletedFile("a.txt").isPresent());

        assertFalse(branch.containsFile("a.txt"));
        assertFalse(branch.getFiles().contains(deletedFile));
        assertEquals(List.of("b.txt"), branch.getFiles().stream().map(TextFile::getName).toList());
    }

    @Test
    void committingARemovalRecordsTheCommitDateAsDeletionDate() throws DomainException {
        Branch branch = branchWith("a.txt", "b.txt");
        branch.commit("initial", List.of("a.txt", "b.txt"), T0);
        branch.removeFile("a.txt");

        branch.commit("remove a", List.of("a.txt"), T1);

        assertTrue(branch.findFile("a.txt").isPresent());
        TextFile deletedFile = branch.findFile("a.txt").orElseThrow();
        assertTrue(deletedFile.isDeleted());
        assertEquals(T1, deletedFile.getDeletionDate().orElseThrow());
        assertFalse(branch.containsFile("a.txt"));
        assertFalse(branch.getFiles().stream().anyMatch(f -> f.getName().equals("a.txt")));
    }

    @Test
    void creatingABranchFromSourcePreservesCommittedDeletedFilesAndTheirDeletionDate() throws DomainException {
        Branch source = branchWith("a.txt", "b.txt");
        source.commit("initial", List.of("a.txt", "b.txt"), T0);
        source.removeFile("a.txt");
        source.commit("remove a", List.of("a.txt"), T1);

        Branch feature = new Branch("feature", source);

        assertTrue(feature.findFile("a.txt").isPresent());
        TextFile copiedDeleted = feature.findFile("a.txt").orElseThrow();
        assertTrue(copiedDeleted.isDeleted());
        assertEquals(T1, copiedDeleted.getDeletionDate().orElseThrow());
        assertFalse(feature.containsFile("a.txt"));
        assertFalse(feature.getFiles().stream().anyMatch(f -> f.getName().equals("a.txt")));
    }

    @Test
    void mergeRejectsNullBranch() throws DomainException {
        Branch branch = new Branch("main");
        assertThrows(NullPointerException.class, () -> merge(branch,null));
    }

    @Test
    void mergeRejectsCurrentBranchWithUncommittedChanges() throws DomainException {
        Branch main = branchWith("a.txt");
        Branch dev = new Branch("dev");

        DomainException e = assertThrows(DomainException.class, () -> merge(main,dev));
        assertEquals(Branch.UNCOMMITTED_CHANGES_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
    }

    @Test
    void mergeRejectsOtherBranchWithUncommittedChanges() throws DomainException {
        Branch main = new Branch("main");
        Branch dev = branchNamedWith("dev", "a.txt");

        DomainException e = assertThrows(DomainException.class, () -> merge(main,dev));
        assertEquals(Branch.UNCOMMITTED_CHANGES_KEY, e.getMessageKey());
        assertEquals(List.of("dev"), e.getParameters());
    }

    @Test
    void mergeRejectsMergingBranchWithItself() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("initial", List.of("a.txt"), T0);

        DomainException e = assertThrows(DomainException.class, () -> merge(main,main));
        assertEquals(Branch.MERGE_SAME_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
    }

    @Test
    void mergeRejectsBranchWithSameName() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("initial", List.of("a.txt"), T0);

        Branch duplicate = branchNamedWith("main", "a.txt");
        duplicate.commit("initial", List.of("a.txt"), T0);

        DomainException e = assertThrows(DomainException.class, () -> merge(main,duplicate));
        assertEquals(Branch.MERGE_SAME_BRANCH_KEY, e.getMessageKey());
        assertEquals(List.of("main"), e.getParameters());
    }

    @Test
    void mergeAddsFilesOnlyInGivenBranch() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("c1", List.of("a.txt"), T0);

        Branch dev = branchNamedWith("dev", "b.txt");
        dev.commit("c2", List.of("b.txt"), T1);

        merge(main,dev);

        assertEquals(2, main.getFiles().size());
        assertTrue(main.containsFile("a.txt"));
        assertTrue(main.containsFile("b.txt"));
        assertEquals("content of b.txt", main.findFile("b.txt").orElseThrow().getContent());

        // Defensive copy check: modifying in main does not affect dev
        main.findFile("b.txt").orElseThrow().setContent("modified in main");
        assertEquals("content of b.txt", dev.findFile("b.txt").orElseThrow().getContent());
    }

    @Test
    void mergeKeepsThisFileVersionWhenMoreRecentThanOther() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("c1", List.of("a.txt"), T0);
        main.findFile("a.txt").orElseThrow().setContent("version 2 on main");
        main.commit("c2", List.of("a.txt"), T2);

        Branch dev = branchNamedWith("dev", "a.txt");
        dev.commit("c1", List.of("a.txt"), T0);
        dev.findFile("a.txt").orElseThrow().setContent("version 2 on dev");
        dev.commit("c2", List.of("a.txt"), T1);

        merge(main,dev);

        assertEquals("version 2 on main", main.findFile("a.txt").orElseThrow().getContent());
        assertEquals(T2, main.findFile("a.txt").orElseThrow().getLastCommitDate().orElseThrow());
    }

    @Test
    void mergeOverwritesWithOtherFileVersionWhenMoreRecentThanThis() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("c1", List.of("a.txt"), T0);
        main.findFile("a.txt").orElseThrow().setContent("version 2 on main");
        main.commit("c2", List.of("a.txt"), T1);

        Branch dev = branchNamedWith("dev", "a.txt");
        dev.commit("c1", List.of("a.txt"), T0);
        dev.findFile("a.txt").orElseThrow().setContent("version 2 on dev");
        dev.commit("c2", List.of("a.txt"), T2);

        merge(main,dev);

        assertEquals("version 2 on dev", main.findFile("a.txt").orElseThrow().getContent());
        assertEquals(T2, main.findFile("a.txt").orElseThrow().getLastCommitDate().orElseThrow());
    }

    @Test
    void mergeWhenOtherDeletedFileIsMoreRecentThanThisFileDeletionWins() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("c1", List.of("a.txt"), T0);
        main.findFile("a.txt").orElseThrow().setContent("version 2 on main");
        main.commit("c2", List.of("a.txt"), T1);

        Branch dev = branchNamedWith("dev", "a.txt");
        dev.commit("c1", List.of("a.txt"), T0);
        dev.removeFile("a.txt");
        dev.commit("remove a", List.of("a.txt"), T2);

        merge(main,dev);

        assertFalse(main.containsFile("a.txt"));
        assertTrue(main.findFile("a.txt").isPresent());
        TextFile file = main.findFile("a.txt").orElseThrow();
        assertTrue(file.isDeleted());
        assertEquals(T2, file.getDeletionDate().orElseThrow());
    }

    @Test
    void mergeWhenThisFileIsMoreRecentThanOtherDeletionFileWins() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("c1", List.of("a.txt"), T0);
        main.findFile("a.txt").orElseThrow().setContent("version 2 on main");
        main.commit("c2", List.of("a.txt"), T2);

        Branch dev = branchNamedWith("dev", "a.txt");
        dev.commit("c1", List.of("a.txt"), T0);
        dev.removeFile("a.txt");
        dev.commit("remove a", List.of("a.txt"), T1);

        merge(main,dev);

        assertTrue(main.containsFile("a.txt"));
        TextFile file = main.findFile("a.txt").orElseThrow();
        assertFalse(file.isDeleted());
        assertEquals("version 2 on main", file.getContent());
        assertEquals(T2, file.getLastCommitDate().orElseThrow());
    }

    @Test
    void mergeWhenThisDeletedFileIsOlderThanOtherModificationModificationWins() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("c1", List.of("a.txt"), T0);
        main.removeFile("a.txt");
        main.commit("remove a", List.of("a.txt"), T1);

        Branch dev = branchNamedWith("dev", "a.txt");
        dev.commit("c1", List.of("a.txt"), T0);
        dev.findFile("a.txt").orElseThrow().setContent("modified on dev");
        dev.commit("dev commit", List.of("a.txt"), T2);

        merge(main,dev);

        assertTrue(main.containsFile("a.txt"));
        TextFile file = main.findFile("a.txt").orElseThrow();
        assertFalse(file.isDeleted());
        assertEquals("modified on dev", file.getContent());
        assertEquals(T2, file.getLastCommitDate().orElseThrow());
    }

    @Test
    void mergeWhenBothFilesHaveSameDateKeepsThisFile() throws DomainException {
        Branch main = branchWith("a.txt");
        main.commit("c1", List.of("a.txt"), T1);
        TextFile mainFile = main.findFile("a.txt").orElseThrow();

        Branch dev = branchNamedWith("dev", "a.txt");
        dev.commit("c1", List.of("a.txt"), T1);

        merge(main,dev);

        assertSame(mainFile, main.findFile("a.txt").orElseThrow());
    }
}