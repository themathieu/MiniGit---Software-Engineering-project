package ch.supsi.minigit.frontend.model.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EditorStateTest {

    @Test
    void aReadOnlyStateHoldsTheFileNameAndHasNothingToSave() {
        EditorState state = new EditorState("a.txt", false, false);

        assertEquals("a.txt", state.fileName());
        assertFalse(state.editing());
        assertFalse(state.pendingEdits());
    }

    @Test
    void pendingEditsWithoutEditingAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new EditorState("a.txt", false, true));
    }

    @Test
    void aNullFileNameIsRejected() {
        assertThrows(NullPointerException.class, () -> new EditorState(null, false, false));
    }
}
