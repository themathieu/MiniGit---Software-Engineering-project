package ch.supsi.minigit.backend.business.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileStatusTest {

    @Test
    void holdsTheNameAndTheState() {
        FileStatus status = new FileStatus("a.txt", FileState.MODIFIED);

        assertEquals("a.txt", status.fileName());
        assertEquals(FileState.MODIFIED, status.state());
    }

    @Test
    void newModifiedAndRemovedFilesAreAccepted() {
        assertDoesNotThrow(() -> new FileStatus("a.txt", FileState.NEW));
        assertDoesNotThrow(() -> new FileStatus("a.txt", FileState.MODIFIED));
        assertDoesNotThrow(() -> new FileStatus("a.txt", FileState.REMOVED));
    }

    @Test
    void anUnchangedFileIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new FileStatus("a.txt", FileState.UNCHANGED));
    }

    @Test
    void nullValuesAreRejected() {
        assertThrows(NullPointerException.class, () -> new FileStatus(null, FileState.NEW));
        assertThrows(NullPointerException.class, () -> new FileStatus("a.txt", null));
    }
}