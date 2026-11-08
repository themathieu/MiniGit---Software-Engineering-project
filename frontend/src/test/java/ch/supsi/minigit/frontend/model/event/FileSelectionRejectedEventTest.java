package ch.supsi.minigit.frontend.model.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileSelectionRejectedEventTest {

    @Test
    void holdsTheFileThatStaysSelected() {
        assertEquals("a.txt", new FileSelectionRejectedEvent("a.txt").currentFileName());
    }

    @Test
    void aNullFileNameIsRejected() {
        assertThrows(NullPointerException.class, () -> new FileSelectionRejectedEvent(null));
    }
}