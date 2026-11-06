package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BranchTest {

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
}