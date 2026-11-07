package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommitTest {

    private static final Instant T0 = Instant.parse("2026-11-06T12:00:00Z");

    @Test
    void createsACommitWithAllFields() throws DomainException {
        TextFile file = new TextFile("README.md");
        Commit commit = new Commit("c1", "initial commit", T0, List.of(file));

        assertEquals("c1", commit.getId());
        assertEquals("initial commit", commit.getMessage());
        assertEquals(T0, commit.getTimestamp());
        assertEquals(List.of(file), commit.getFiles());
    }

    @Test
    void anEmptyFilesListIsAllowed() {
        Commit commit = new Commit("c1", "empty commit", T0, List.of());

        assertTrue(commit.getFiles().isEmpty());
    }

    @Test
    void rejectsNullOrBlankId() {
        assertThrows(NullPointerException.class, () -> new Commit(null, "msg", T0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Commit("", "msg", T0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Commit("   ", "msg", T0, List.of()));
    }

    @Test
    void rejectsNullOrBlankMessage() {
        assertThrows(NullPointerException.class, () -> new Commit("c1", null, T0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Commit("c1", "", T0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Commit("c1", "   ", T0, List.of()));
    }

    @Test
    void rejectsNullTimestamp() {
        assertThrows(NullPointerException.class, () -> new Commit("c1", "msg", null, List.of()));
    }

    @Test
    void rejectsNullFiles() {
        assertThrows(NullPointerException.class, () -> new Commit("c1", "msg", T0, null));
    }

    @Test
    void filesSnapshotCannotBeModifiedFromOutside() throws DomainException {
        TextFile file = new TextFile("a.txt");
        Commit commit = new Commit("c1", "msg", T0, List.of(file));

        assertThrows(UnsupportedOperationException.class,
                () -> commit.getFiles().add(new TextFile("b.txt")));
    }

    @Test
    void filesSnapshotIsIsolatedFromChangesToTheOriginalList() throws DomainException {
        TextFile file1 = new TextFile("a.txt");
        TextFile file2 = new TextFile("b.txt");
        List<TextFile> originalList = new ArrayList<>(List.of(file1));

        Commit commit = new Commit("c1", "msg", T0, originalList);
        originalList.add(file2);

        assertEquals(List.of(file1), commit.getFiles());
    }

    @Test
    void modifyingAFileAfterCommitDoesNotAffectTheCommitSnapshot() throws DomainException {
        TextFile file = new TextFile("a.txt");
        file.setContent("original");
        Commit commit = new Commit("c1", "msg", T0, List.of(file));

        file.setContent("modified in working set");

        assertEquals("original", commit.getFiles().get(0).getContent());
    }

    @Test
    void modifyingAFileObtainedFromCommitDoesNotAffectTheCommitSnapshot() throws DomainException {
        TextFile file = new TextFile("a.txt");
        file.setContent("original");
        Commit commit = new Commit("c1", "msg", T0, List.of(file));

        commit.getFiles().get(0).setContent("tampered");

        assertEquals("original", commit.getFiles().get(0).getContent());
    }

    @Test
    void commitsWithTheSameIdAreEqual() {
        Commit c1 = new Commit("c1", "msg 1", T0, List.of());
        Commit c2 = new Commit("c1", "msg 2", T0, List.of());
        Commit c3 = new Commit("c2", "msg 1", T0, List.of());

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertNotEquals(c1, c3);
        assertNotEquals(c1, null);
        assertNotEquals(c1, "c1");
    }

    @Test
    void toStringContainsIdAndMessage() {
        Commit commit = new Commit("c1", "init", T0, List.of());

        assertTrue(commit.toString().contains("c1"));
        assertTrue(commit.toString().contains("init"));
    }
}
