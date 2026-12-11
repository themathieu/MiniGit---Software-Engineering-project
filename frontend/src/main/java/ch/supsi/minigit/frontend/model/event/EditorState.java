package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

public record EditorState(String fileName, boolean editing, boolean pendingEdits) {

    public EditorState {
        Objects.requireNonNull(fileName, "fileName cannot be null");
        if (pendingEdits && !editing) {
            throw new IllegalArgumentException("pending edits exist only while editing");
        }
    }
}
