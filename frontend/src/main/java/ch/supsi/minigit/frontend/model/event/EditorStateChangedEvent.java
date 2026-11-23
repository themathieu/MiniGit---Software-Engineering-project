package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

// the editor session changed: file shown, editing or not, unsaved edits or not
public final class EditorStateChangedEvent extends AbstractEvent {

    public static final String PROPERTY_NAME = "editorState";

    private final EditorState newState;

    public EditorStateChangedEvent(Object source, EditorState oldState, EditorState newState) {
        super(source, PROPERTY_NAME, oldState, Objects.requireNonNull(newState, "newState cannot be null"));
        this.newState = newState;
    }

    public String fileName() {
        return this.newState.fileName();
    }

    public boolean editing() {
        return this.newState.editing();
    }

    public boolean pendingEdits() {
        return this.newState.pendingEdits();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return this.newState.equals(((EditorStateChangedEvent) other).newState);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.newState);
    }

    @Override
    public String toString() {
        return "EditorStateChangedEvent[newState=" + this.newState + "]";
    }
}