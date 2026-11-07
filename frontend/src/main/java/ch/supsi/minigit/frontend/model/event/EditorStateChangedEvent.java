package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

public record EditorStateChangedEvent(String fileName, boolean editing, boolean pendingEdits) implements ModelEvent {

    public EditorStateChangedEvent {
        Objects.requireNonNull(fileName, "fileName cannot be null");
        if (pendingEdits && !editing) {
            throw new IllegalArgumentException("pending edits exist only while editing");
        }
    }

    public static EditorStateChangedEvent readOnly(String fileName) {
        return new EditorStateChangedEvent(fileName, false, false);
    }
}