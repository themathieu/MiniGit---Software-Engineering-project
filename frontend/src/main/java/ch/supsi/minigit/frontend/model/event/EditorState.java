package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

// the state of the editor session
public record EditorState(String fileName, boolean editing, boolean pendingEdits) {

    public EditorState {
        Objects.requireNonNull(fileName, "fileName cannot be null");
        if (pendingEdits && !editing) {
            throw new IllegalArgumentException("pending edits exist only while editing");
        }
    }

    public static EditorState readOnly(String fileName) {
        return new EditorState(fileName, false, false);
    }
}
