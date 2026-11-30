package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class TextFile {

    public static final String INVALID_STATE_KEY = "error.file.state.invalid";

    private final String name;
    private final Clock clock;

    private String content;
    private String committedContent;
    private Instant lastModified;
    private Instant lastCommitDate;
    private boolean deleted;
    private Instant deletionDate;

    public TextFile(String name) throws DomainException {
        this(name, Clock.systemUTC());
    }

    public TextFile(String name, Clock clock) throws DomainException {
        this.name = Names.requireValid(name);
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null");
        this.content = "";
        this.committedContent = null;
        this.lastModified = clock.instant();
        this.deleted = false;
        this.deletionDate = null;
    }

    public TextFile(TextFile other) {
        Objects.requireNonNull(other, "other cannot be null");
        this.name = other.name;
        this.clock = other.clock;
        this.content = other.content;
        this.committedContent = other.committedContent;
        this.lastModified = other.lastModified;
        this.lastCommitDate = other.lastCommitDate;
        this.deleted = other.deleted;
        this.deletionDate = other.deletionDate;
    }

    // rebuild a file as it was saved, with its dates.
    public static TextFile restore(String name, String content, String committedContent, Instant lastModified, Instant lastCommitDate, boolean deleted, Instant deletionDate) throws DomainException {

        TextFile file = new TextFile(name);
        boolean impossible = content == null
                || lastModified == null
                || (committedContent == null) != (lastCommitDate == null)
                || (deletionDate != null && !deleted)
                || (deleted && committedContent == null);

        if (impossible) {
            throw new DomainException(INVALID_STATE_KEY, name);
        }

        file.content = content;
        file.committedContent = committedContent;
        file.lastModified = lastModified;
        file.lastCommitDate = lastCommitDate;
        file.deleted = deleted;
        file.deletionDate = deletionDate;
        return file;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        TextFile textFile = (TextFile) o;
        return deleted == textFile.deleted
                && name.equals(textFile.name)
                && Objects.equals(content, textFile.content)
                && lastModified.equals(textFile.lastModified)
                && Objects.equals(deletionDate, textFile.deletionDate);
    }

    @Override
    public int hashCode() {
        int result = name.hashCode();
        result = 31 * result + Objects.hashCode(content);
        result = 31 * result + lastModified.hashCode();
        result = 31 * result + Boolean.hashCode(deleted);
        result = 31 * result + Objects.hashCode(deletionDate);
        return result;
    }

    public String getName() {
        return name;
    }

    public String getContent() {
        return content;
    }

    public Optional<String> getCommittedContent() {
        return Optional.ofNullable(committedContent);
    }

    public Instant getLastModified() {
        return lastModified;
    }

    public Optional<Instant> getLastCommitDate() {
        return Optional.ofNullable(lastCommitDate);
    }

    public boolean isDeleted() {
        return deleted;
    }

    public Optional<Instant> getDeletionDate() {
        return Optional.ofNullable(deletionDate);
    }

    public Optional<Instant> getLastDeletionDate() {
        return getDeletionDate();
    }

    public Optional<Instant> getLastRelevantDate() {
        return isDeleted() ? getDeletionDate() : getLastCommitDate();
    }

    public FileState getState() {
        if (deleted) {
            return deletionDate == null ? FileState.REMOVED : FileState.UNCHANGED;
        }
        if (committedContent == null) {
            return FileState.NEW;
        }

        return committedContent.equals(content) ? FileState.UNCHANGED : FileState.MODIFIED;
    }

    public void setContent(String newContent) {
        this.content = Objects.requireNonNull(newContent, "Content cannot be null");
        this.lastModified = clock.instant();
    }

    public void markDeleted() {
        this.deleted = true;
    }

    public void markDeleted(Instant deletionDate) {
        this.deleted = true;
        this.deletionDate = Objects.requireNonNull(deletionDate, "deletion date cannot be null");
    }

    public void markCommitted(Instant commitDate) {
        Objects.requireNonNull(commitDate, "Commit date cannot be null");
        this.lastCommitDate = commitDate;
        this.committedContent = content;
    }

    @Override
    public String toString() {
        return name;
    }
}
