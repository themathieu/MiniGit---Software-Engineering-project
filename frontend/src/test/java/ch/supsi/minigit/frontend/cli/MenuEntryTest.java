package ch.supsi.minigit.frontend.cli;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MenuEntryTest {

    @Test
    void nullLabelOrActionIsRejected() {
        assertThrows(NullPointerException.class, () -> new MenuEntry(null, false, () -> {}));
        assertThrows(NullPointerException.class, () -> new MenuEntry("label", false, null));
    }
}