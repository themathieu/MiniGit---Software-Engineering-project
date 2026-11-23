package ch.supsi.minigit.frontend.model.event;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrentFileChangedEventTest {

    @Test
    void holdsTheNameAndTheContentOfTheFile() {
        CurrentFileChangedEvent event = new CurrentFileChangedEvent(SOURCE, "a.txt", "hello");

        assertEquals("a.txt", event.fileName());
        assertEquals("hello", event.content());
        assertTrue(event.hasFile());
    }

    @Test
    void noneHasNoFileAndNoContent() {
        CurrentFileChangedEvent event = CurrentFileChangedEvent.none(SOURCE);

        assertFalse(event.hasFile());
        assertEquals("", event.fileName());
        assertEquals("", event.content());
    }

    @Test
    void nullValuesAreRejected() {
        assertThrows(NullPointerException.class, () -> new CurrentFileChangedEvent(SOURCE, null, ""));
        assertThrows(NullPointerException.class, () -> new CurrentFileChangedEvent(SOURCE, "a.txt", null));
    }
}