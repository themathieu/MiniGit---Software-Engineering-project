package ch.supsi.minigit.backend.application;

import java.util.Objects;

public record PendingFile(String name, PendingChange change) {

    public PendingFile {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(change, "change must not be null");
    }
}
