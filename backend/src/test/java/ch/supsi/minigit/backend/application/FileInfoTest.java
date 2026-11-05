package ch.supsi.minigit.backend.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileInfoTest {

    @Test
    void keepsTheName() {
        assertEquals("a.txt", new FileInfo("a.txt").name());
    }

    @Test
    void rejectsANullName() {
        assertThrows(NullPointerException.class, () -> new FileInfo(null));
    }
}
