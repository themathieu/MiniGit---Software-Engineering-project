package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;


public record CurrentFileChangedEvent(String fileName, String content) implements ModelEvent {

    public CurrentFileChangedEvent {
        Objects.requireNonNull(fileName, "fileName cannot be null");
        Objects.requireNonNull(content, "content cannot be null");
    }


    public static CurrentFileChangedEvent none() {
        return new CurrentFileChangedEvent("", "");
    }

    public boolean hasFile() {
        return !fileName.isEmpty();
    }
}