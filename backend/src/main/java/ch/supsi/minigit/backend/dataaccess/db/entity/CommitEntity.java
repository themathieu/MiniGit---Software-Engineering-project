package ch.supsi.minigit.backend.dataaccess.db.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import org.hibernate.Length;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// A commit of a branch with the snapshot of its files
@Entity
@Table(name = "commits")
public class CommitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "commit_uid", nullable = false)
    private String commitId;

    @Column(name = "message", nullable = false, length = Length.LONG32)
    private String message;

    @Column(name = "committed_at", nullable = false)
    private Instant timestamp;

    @ElementCollection
    @CollectionTable(name = "commit_files", joinColumns = @JoinColumn(name = "commit_id"))
    @OrderColumn(name = "list_index")
    private List<FileEmbeddable> files = new ArrayList<>();

    protected CommitEntity() {
        // for JPA
    }

    CommitEntity(String commitId, String message, Instant timestamp, List<FileEmbeddable> files) {
        this.commitId = commitId;
        this.message = message;
        this.timestamp = timestamp;
        this.files = files == null ? null : new ArrayList<>(files);
    }

    String getCommitId() {
        return commitId;
    }

    String getMessage() {
        return message;
    }

    Instant getTimestamp() {
        return timestamp;
    }

    List<FileEmbeddable> getFiles() {
        return files;
    }

}
