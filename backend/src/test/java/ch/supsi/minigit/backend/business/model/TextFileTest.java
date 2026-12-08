package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class TextFileTest {

    private static final Instant T0 = Instant.parse("2026-10-19T10:00:00Z");
    private static final Instant T1 = Instant.parse("2026-10-19T11:30:00Z");


    private static final class TestClock extends Clock {
        private Instant now;

        TestClock(Instant start) {
            this.now = start;
        }

        void set(Instant instant) {
            this.now = instant;
        }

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
            return now;
        }
    }

    @Test
    void aNewFileIsEmptyNeverCommittedAndNew() throws DomainException {
        TextFile file = new TextFile("README.md", new TestClock(T0));

        assertEquals("README.md", file.getName());
        assertEquals("", file.getContent());
        assertTrue(file.getCommittedContent().isEmpty());
        assertEquals(FileState.NEW, file.getState());
        assertEquals(T0, file.getLastModified());
    }

    @Test
    void setContentReplacesTheWholeContentAndUpdatesTheModificationTime() throws DomainException {
        TestClock clock = new TestClock(T0);
        TextFile file = new TextFile("notes.txt", clock);
        file.setContent("first version");

        clock.set(T1);
        file.setContent("second version");

        assertEquals("second version", file.getContent());
        assertEquals(T1, file.getLastModified());
    }

    @Test
    void aFileStaysNewUntilItIsCommitted() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));

        file.setContent("hello");

        assertEquals(FileState.NEW, file.getState());
    }

    @Test
    void aCommittedFileWithoutChangesIsUnchanged() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));
        file.setContent("hello");

        file.markCommitted(T0);

        assertEquals(FileState.UNCHANGED, file.getState());
        assertEquals("hello", file.getCommittedContent().orElseThrow());
    }

    @Test
    void anEmptyFileCanBeCommitted() throws DomainException {
        TextFile file = new TextFile("empty.txt", new TestClock(T0));

        file.markCommitted(T0);

        assertEquals(FileState.UNCHANGED, file.getState());
        assertEquals("", file.getCommittedContent().orElseThrow());
    }

    @Test
    void savingAfterACommitMakesTheFileModifiedWithoutTouchingTheCommittedVersion() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));
        file.setContent("hello");
        file.markCommitted(T0);

        file.setContent("hello world");

        assertEquals(FileState.MODIFIED, file.getState());
        assertEquals("hello world", file.getContent());
        assertEquals("hello", file.getCommittedContent().orElseThrow());
    }

    @Test
    void savingBackTheCommittedContentMakesTheFileUnchangedAgain() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));
        file.setContent("hello");
        file.markCommitted(T0);
        file.setContent("hello world");

        file.setContent("hello");

        assertEquals(FileState.UNCHANGED, file.getState());
    }

    @Test
    void aNewFileHasNoCommitDate() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));

        assertTrue(file.getLastCommitDate().isEmpty());
    }

    @Test
    void markCommittedRecordsTheCommitDate() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));
        file.setContent("hello");

        file.markCommitted(T1);

        assertEquals(T1, file.getLastCommitDate().orElseThrow());
        assertEquals(FileState.UNCHANGED, file.getState());
    }

    @Test
    void savingAfterACommitKeepsTheCommitDateAndMakesTheFileNotCommitted() throws DomainException {
        TestClock clock = new TestClock(T0);
        TextFile file = new TextFile("notes.txt", clock);
        file.setContent("hello");
        file.markCommitted(T0);

        clock.set(T1);
        file.setContent("hello world");

        assertEquals(T0, file.getLastCommitDate().orElseThrow());
        assertEquals(T1, file.getLastModified());
        assertEquals(FileState.MODIFIED, file.getState());
    }

    @Test
    void aSecondCommitReplacesTheCommitDate() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));
        file.markCommitted(T0);
        file.setContent("hello");

        file.markCommitted(T1);

        assertEquals(T1, file.getLastCommitDate().orElseThrow());
    }

    @Test
    void theCopyKeepsTheLastCommitDate() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));
        file.setContent("hello");
        file.markCommitted(T1);

        TextFile copy = new TextFile(file);

        assertEquals(T1, copy.getLastCommitDate().orElseThrow());
        assertEquals(FileState.UNCHANGED, copy.getState());
    }

    @Test
    void markCommittedRejectsANullDate() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));

        assertThrows(NullPointerException.class, () -> file.markCommitted(null));
        assertTrue(file.getLastCommitDate().isEmpty());
        assertEquals(FileState.NEW, file.getState());
    }

    @Test
    void rejectsNullContent() throws DomainException {
        TextFile file = new TextFile("notes.txt", new TestClock(T0));

        assertThrows(NullPointerException.class, () -> file.setContent(null));
        assertEquals("", file.getContent());
    }

    @Test
    void rejectsInvalidNames() {
        DomainException blank = assertThrows(DomainException.class, () -> new TextFile(" "));
        assertEquals(Names.BLANK_NAME_KEY, blank.getMessageKey());

        DomainException invalid = assertThrows(DomainException.class, () -> new TextFile("src/Main.java"));
        assertEquals(Names.INVALID_NAME_KEY, invalid.getMessageKey());
    }

    @Test
    void rejectsANullClock() {
        assertThrows(NullPointerException.class, () -> new TextFile("notes.txt", null));
    }

    @Test
    void theDefaultConstructorUsesTheCurrentTime() throws DomainException {
        Instant before = Instant.now();
        TextFile file = new TextFile("notes.txt");
        Instant after = Instant.now();

        assertFalse(file.getLastModified().isBefore(before));
        assertFalse(file.getLastModified().isAfter(after));
    }

    @Test
    void copyConstructorCopiesAllFields() throws DomainException {
        TestClock clock = new TestClock(T0);
        TextFile original = new TextFile("a.txt", clock);
        original.setContent("v1");
        original.markCommitted(clock.instant());

        TextFile copy = new TextFile(original);

        assertEquals(original, copy);
        assertEquals("a.txt", copy.getName());
        assertEquals("v1", copy.getContent());
        assertEquals("v1", copy.getCommittedContent().orElseThrow());
        assertEquals(T0, copy.getLastModified());
    }

    @Test
    void copyConstructorRejectsNull() {
        assertThrows(NullPointerException.class, () -> new TextFile((TextFile) null));
    }

    @Test
    void textFilesWithTheSamePropertiesAreEqual() throws DomainException {
        TestClock clock = new TestClock(T0);
        TextFile f1 = new TextFile("a.txt", clock);
        TextFile f2 = new TextFile("a.txt", clock);

        assertEquals(f1, f2);
        assertEquals(f1.hashCode(), f2.hashCode());
        assertNotEquals(f1, null);
    }

    @Test
    void aNewFileIsNotDeletedAndHasNoDeletionDate() throws DomainException {
        TextFile file = new TextFile("a.txt", new TestClock(T0));

        assertFalse(file.isDeleted());
        assertTrue(file.getDeletionDate().isEmpty());
        assertTrue(file.getLastDeletionDate().isEmpty());
    }

    @Test
    void markDeletedMarksTheFileAsDeletedWithoutDeletionDateAndStateRemoved() throws DomainException {
        TextFile file = new TextFile("a.txt", new TestClock(T0));
        file.setContent("hello");
        file.markCommitted(T0);

        file.markDeleted();

        assertTrue(file.isDeleted());
        assertTrue(file.getDeletionDate().isEmpty());
        assertTrue(file.getLastDeletionDate().isEmpty());
        assertEquals(FileState.REMOVED, file.getState());
    }

    @Test
    void markDeletedWithDateRecordsTheDeletionDateAndStateUnchanged() throws DomainException {
        TextFile file = new TextFile("a.txt", new TestClock(T0));
        file.setContent("hello");
        file.markCommitted(T0);

        file.markDeleted(T1);

        assertTrue(file.isDeleted());
        assertEquals(T1, file.getDeletionDate().orElseThrow());
        assertEquals(T1, file.getLastDeletionDate().orElseThrow());
        assertEquals(FileState.UNCHANGED, file.getState());
    }

    @Test
    void markDeletedWithDateRejectsNullDate() throws DomainException {
        TextFile file = new TextFile("a.txt", new TestClock(T0));

        assertThrows(NullPointerException.class, () -> file.markDeleted(null));
    }

    @Test
    void copyConstructorCopiesDeletionStatusAndDate() throws DomainException {
        TextFile original = new TextFile("a.txt", new TestClock(T0));
        original.setContent("v1");
        original.markCommitted(T0);
        original.markDeleted(T1);

        TextFile copy = new TextFile(original);

        assertTrue(copy.isDeleted());
        assertEquals(T1, copy.getDeletionDate().orElseThrow());
        assertEquals(original, copy);
    }

    @Test
    void getLastRelevantDateReturnsEmptyForUncommittedFile() throws DomainException {
        TextFile file = new TextFile("a.txt", new TestClock(T0));

        assertTrue(file.getLastRelevantDate().isEmpty());
    }

    @Test
    void getLastRelevantDateReturnsCommitDateForCommittedActiveFile() throws DomainException {
        TextFile file = new TextFile("a.txt", new TestClock(T0));
        file.markCommitted(T0);

        assertEquals(T0, file.getLastRelevantDate().orElseThrow());
    }

    @Test
    void getLastRelevantDateReturnsDeletionDateForCommittedDeletedFile() throws DomainException {
        TextFile file = new TextFile("a.txt", new TestClock(T0));
        file.markCommitted(T0);
        file.markDeleted(T1);

        assertEquals(T1, file.getLastRelevantDate().orElseThrow());
    }

    @Test
    void restoreKeepsEveryValueOfTheSavedFile() throws DomainException {
        TextFile file = TextFile.restore("a.txt", "edited", "saved", T1, T0, false, null);

        assertEquals("a.txt", file.getName());
        assertEquals("edited", file.getContent());
        assertEquals("saved", file.getCommittedContent().orElseThrow());
        assertEquals(T1, file.getLastModified());
        assertEquals(T0, file.getLastCommitDate().orElseThrow());
        assertFalse(file.isDeleted());
        assertTrue(file.getDeletionDate().isEmpty());
        assertEquals(FileState.MODIFIED, file.getState());
    }

    @Test
    void restoreOfAFileNeverCommittedIsNew() throws DomainException {
        TextFile file = TextFile.restore("a.txt", "", null, T0, null, false, null);

        assertEquals(FileState.NEW, file.getState());
        assertTrue(file.getCommittedContent().isEmpty());
        assertTrue(file.getLastCommitDate().isEmpty());
    }

    @Test
    void restoreOfARemovedFileKeepsTheStateOfItsRemoval() throws DomainException {
        TextFile notCommitted = TextFile.restore("a.txt", "x", "x", T0, T0, true, null);
        TextFile committed = TextFile.restore("a.txt", "x", "x", T0, T0, true, T1);

        assertTrue(notCommitted.isDeleted());
        assertEquals(FileState.REMOVED, notCommitted.getState());
        assertTrue(committed.isDeleted());
        assertEquals(FileState.UNCHANGED, committed.getState());
        assertEquals(T1, committed.getDeletionDate().orElseThrow());
        assertEquals(T1, committed.getLastRelevantDate().orElseThrow());
    }

    @Test
    void aRestoredFileCanBeEditedAndCommittedAgain() throws DomainException {
        TextFile file = TextFile.restore("a.txt", "saved", "saved", T0, T0, false, null);

        file.setContent("edited");
        assertEquals(FileState.MODIFIED, file.getState());
        assertTrue(file.getLastModified().isAfter(T1));

        file.markCommitted(T1);
        assertEquals(FileState.UNCHANGED, file.getState());
        assertEquals(T1, file.getLastCommitDate().orElseThrow());
    }

    @Test
    void restoreRefusesAStateAFileCannotHave() {
        Object[][] impossible = {
                {null, "saved", T0, T0, false, null},      // no content
                {"x", "saved", null, T0, false, null},     // no date of the last change
                {"x", "saved", T0, null, false, null},     // committed content without commit date
                {"x", null, T0, T0, false, null},          // commit date without committed content
                {"x", "saved", T0, T0, false, T1},         // removal date of a file that is not removed
                {"x", null, T0, null, true, null},         // removed but never committed: it would have disappeared
        };
        for (Object[] c : impossible) {
            DomainException e = assertThrows(DomainException.class, () -> TextFile.restore("a.txt", (String) c[0],
                    (String) c[1], (Instant) c[2], (Instant) c[3], (boolean) c[4], (Instant) c[5]));

            assertEquals(TextFile.INVALID_STATE_KEY, e.getMessageKey());
            assertEquals(java.util.List.of("a.txt"), e.getParameters());
        }
    }

    @Test
    void restoreRefusesAnInvalidName() {
        DomainException e = assertThrows(DomainException.class,
                () -> TextFile.restore("../a.txt", "", null, T0, null, false, null));

        assertEquals(Names.INVALID_NAME_KEY, e.getMessageKey());
        assertEquals(java.util.List.of("../a.txt"), e.getParameters());
    }
}