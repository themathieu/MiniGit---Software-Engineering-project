package ch.supsi.minigit.backend.dataaccess.format;

import java.time.Instant;
import java.util.List;

// The schema of a saved repository: what the JSON file holds, independent of the domain classes.
public record RepositoryDocument(int formatVersion, String currentBranch, List<BranchDocument> branches) {

    public static final int CURRENT_VERSION = 1;

    // key of every error of a document that cannot be read as a repo
    public static final String INVALID_KEY = "error.repository.format.invalid";

    // A branch with all its files and its commit history (the removed ones too)
    public record BranchDocument(String name, List<FileDocument> files, List<CommitDocument> commits) { }

    // A commit with the snapshot of the files it recorded
    public record CommitDocument(String id, String message, Instant timestamp, List<FileDocument> files) { }

    // A file with its saved content, its last committed content and its dates
    public record FileDocument(String name, String content, String committedContent, Instant lastModified,
                               Instant lastCommitDate, boolean deleted, Instant deletionDate) { }
}
