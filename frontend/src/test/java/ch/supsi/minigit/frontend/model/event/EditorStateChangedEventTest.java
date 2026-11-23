package ch.supsi.minigit.frontend.model.event;

import org.junit.jupiter.api.Test;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;
import static org.junit.jupiter.api.Assertions.*;

class EditorStateChangedEventTest {

    @Test
    void holdsTheNewStateOfTheEditor() {
        EditorStateChangedEvent event = new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, true));

        assertEquals("a.txt", event.fileName());
        assertTrue(event.editing());
        assertTrue(event.pendingEdits());
    }

    @Test
    void isAPropertyEventWithTheOldAndTheNewState() {
        EditorState old = EditorState.readOnly("a.txt");
        EditorState current = new EditorState("a.txt", true, false);

        EditorStateChangedEvent event = new EditorStateChangedEvent(SOURCE, old, current);

        assertEquals(EditorStateChangedEvent.PROPERTY_NAME, event.getPropertyName());
        assertEquals(old, event.getOldValue());
        assertEquals(current, event.getNewValue());
    }

    @Test
    void aMissingNewStateIsRejected() {
        assertThrows(NullPointerException.class, () -> new EditorStateChangedEvent(SOURCE, null, null));
    }

    @Test
    void twoEventsWithTheSameNewStateAreEqualWhateverTheSourceAndTheOldState() {
        EditorStateChangedEvent first = new EditorStateChangedEvent(SOURCE, null, EditorState.readOnly("a.txt"));
        EditorStateChangedEvent second = new EditorStateChangedEvent(new Object(), EditorState.readOnly("b.txt"), EditorState.readOnly("a.txt"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, false)));
    }
}
