package ch.supsi.minigit.frontend.model.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EditorStateChangedEventTest {

    @Test
    void holdsTheStateOfTheEditor() {
        EditorStateChangedEvent event = new EditorStateChangedEvent("a.txt", true, true);

        assertEquals("a.txt", event.fileName());
        assertTrue(event.editing());
        assertTrue(event.pendingEdits());
    }

    @Test
    void readOnlyIsNotEditingAndHasNothingToSave() {
        EditorStateChangedEvent event = EditorStateChangedEvent.readOnly("a.txt");

        assertFalse(event.editing());
        assertFalse(event.pendingEdits());
    }

    @Test
    void pendingEditsWithoutEditingAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new EditorStateChangedEvent("a.txt", false, true));
    }

    @Test
    void aNullFileNameIsRejected() {
        assertThrows(NullPointerException.class, () -> new EditorStateChangedEvent(null, false, false));
    }
}