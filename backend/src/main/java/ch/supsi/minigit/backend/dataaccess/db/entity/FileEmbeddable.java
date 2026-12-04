package ch.supsi.minigit.backend.dataaccess.db.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.Length;

import java.time.Instant;

// A file as stored in the database
@Embeddable
public class FileEmbeddable {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "content", nullable = false, length = Length.LONG32)
    private String content;

    // null until the first commit of the file
    @Column(name = "committed_content", length = Length.LONG32)
    private String committedContent;

    @Column(name = "last_modified", nullable = false)
    private Instant lastModified;

    @Column(name = "last_commit_date")
    private Instant lastCommitDate;

    @Column(name = "deleted", nullable = false)
    private boolean deleted;

    @Column(name = "deletion_date")
    private Instant deletionDate;

    protected FileEmbeddable() {
        // for JPA
    }

    FileEmbeddable(String name, String content, String committedContent, Instant lastModified, Instant lastCommitDate, boolean deleted, Instant deletionDate) {
        this.name = name;
        this.content = content;
        this.committedContent = committedContent;
        this.lastModified = lastModified;
        this.lastCommitDate = lastCommitDate;
        this.deleted = deleted;
        this.deletionDate = deletionDate;
    }

    String getName() {
        return name;
    }

    String getContent() {
        return content;
    }

    String getCommittedContent() {
        return committedContent;
    }

    Instant getLastModified() {
        return lastModified;
    }

    Instant getLastCommitDate() {
        return lastCommitDate;
    }

    boolean isDeleted() {
        return deleted;
    }

    Instant getDeletionDate() {
        return deletionDate;
    }

}
