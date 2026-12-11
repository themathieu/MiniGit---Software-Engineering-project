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
    }

    @Test
    void noneHasNoFileNameAndNoContent() {
        CurrentFileChangedEvent event = CurrentFileChangedEvent.none(SOURCE);

        assertEquals("", event.fileName());
        assertEquals("", event.content());
    }

    @Test
    void nullValuesAreRejected() {
        assertThrows(NullPointerException.class, () -> new CurrentFileChangedEvent(SOURCE, null, ""));
        assertThrows(NullPointerException.class, () -> new CurrentFileChangedEvent(SOURCE, "a.txt", null));
    }
}