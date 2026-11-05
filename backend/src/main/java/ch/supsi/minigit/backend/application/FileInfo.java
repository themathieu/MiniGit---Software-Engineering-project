package ch.supsi.minigit.backend.application;

import java.util.Objects;

// what the frontend may know about a file: a plain value, not the business TextFile.
public record FileInfo(String name) {

    public FileInfo {
        Objects.requireNonNull(name, "name must not be null");
    }

}
