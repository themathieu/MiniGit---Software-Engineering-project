package ch.supsi.minigit.backend.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PendingFileTest {

    @Test
    void holdsTheNameAndTheChange() {
        PendingFile file = new PendingFile("a.txt", PendingChange.REMOVED);

        assertEquals("a.txt", file.name());
        assertEquals(PendingChange.REMOVED, file.change());
    }

    @Test
    void filesWithTheSameNameAndChangeAreEqual() {
        assertEquals(new PendingFile("a.txt", PendingChange.NEW), new PendingFile("a.txt", PendingChange.NEW));
        assertNotEquals(new PendingFile("a.txt", PendingChange.NEW), new PendingFile("a.txt", PendingChange.MODIFIED));
    }

    @Test
    void nullValuesAreRejected() {
        assertThrows(NullPointerException.class, () -> new PendingFile(null, PendingChange.NEW));
        assertThrows(NullPointerException.class, () -> new PendingFile("a.txt", null));
    }
}