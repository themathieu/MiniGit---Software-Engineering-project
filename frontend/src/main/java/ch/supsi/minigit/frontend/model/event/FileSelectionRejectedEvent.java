package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

public record FileSelectionRejectedEvent(String currentFileName) implements ModelEvent {

    public FileSelectionRejectedEvent {
        Objects.requireNonNull(currentFileName, "currentFileName cannot be null");
    }
}