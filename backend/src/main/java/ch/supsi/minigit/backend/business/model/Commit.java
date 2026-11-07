package ch.supsi.minigit.backend.business.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public final class Commit {
    private final String id;
    private final String message;
    private final Instant timestamp;
    private final List<TextFile> files;

    public Commit(String id, String message, Instant timestamp, List<TextFile> files) {
        Objects.requireNonNull(id, "id cannot be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id cannot be blank");
        }
        Objects.requireNonNull(message, "message cannot be null");
        if (message.isBlank()) {
            throw new IllegalArgumentException("message cannot be blank");
        }
        this.id = id;
        this.message = message;
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp cannot be null");
        Objects.requireNonNull(files, "files cannot be null");
        this.files = files.stream()
                .map(TextFile::new)
                .toList();
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public List<TextFile> getFiles() {
        return files.stream()
                .map(TextFile::new)
                .toList();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Commit commit = (Commit) o;
        return id.equals(commit.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Commit{" +
                "id='" + id + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", files=" + files.size() +
                '}';
    }
}
