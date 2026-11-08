package ch.supsi.minigit.backend.business.model;

import java.util.Objects;

public record FileStatus(String fileName, FileState state) {

    public FileStatus {
        Objects.requireNonNull(fileName, "fileName cannot be null");
        Objects.requireNonNull(state, "state cannot be null");
        if (state == FileState.UNCHANGED) {
            throw new IllegalArgumentException("an unchanged file needs no commit");
        }
    }
}