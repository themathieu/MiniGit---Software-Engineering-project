package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class TextFile {

    private final String name;
    private final Clock clock;

    private String content;
    private String committedContent;
    private Instant lastModified;
    private Instant lastCommitDate;

    public TextFile(String name) throws DomainException {
        this(name, Clock.systemUTC());
    }

    public TextFile(String name, Clock clock) throws DomainException {
        this.name = Names.requireValid(name);
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null");
        this.content = "";
        this.committedContent = null;
        this.lastModified = clock.instant();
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

    public FileState getState() {
        if (committedContent == null)
            return FileState.NEW;

        return committedContent.equals(content) ? FileState.UNCHANGED : FileState.MODIFIED;
    }

    public void setContent(String newContent) {
        this.content = Objects.requireNonNull(newContent, "Content cannot be null");
        this.lastModified = clock.instant();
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
