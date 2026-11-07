package ch.supsi.minigit.frontend.model.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrentFileChangedEventTest {

    @Test
    void holdsTheNameAndTheContentOfTheFile() {
        CurrentFileChangedEvent event = new CurrentFileChangedEvent("a.txt", "hello");

        assertEquals("a.txt", event.fileName());
        assertEquals("hello", event.content());
        assertTrue(event.hasFile());
    }

    @Test
    void noneHasNoFileAndNoContent() {
        CurrentFileChangedEvent event = CurrentFileChangedEvent.none();

        assertFalse(event.hasFile());
        assertEquals("", event.fileName());
        assertEquals("", event.content());
    }

    @Test
    void nullValuesAreRejected() {
        assertThrows(NullPointerException.class, () -> new CurrentFileChangedEvent(null, ""));
        assertThrows(NullPointerException.class, () -> new CurrentFileChangedEvent("a.txt", null));
    }
}