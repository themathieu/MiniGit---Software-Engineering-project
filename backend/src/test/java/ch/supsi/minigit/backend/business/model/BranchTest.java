package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BranchTest {

    private static final Instant T0 = Instant.parse("2026-11-07T10:00:00Z");
    private static final Instant T1 = Instant.parse("2026-11-07T11:00:00Z");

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
        Branch branch = new Branch("main");
        for (String name : fileNames) {
            TextFile file = new TextFile(name);
            file.setContent("content of " + name);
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
}