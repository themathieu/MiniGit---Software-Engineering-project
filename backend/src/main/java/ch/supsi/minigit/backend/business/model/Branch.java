package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import java.time.Instant;

import java.util.*;

public final class Branch {

    private final String name;

    private final Map<String, TextFile> files = new LinkedHashMap<>();

    private final List<Commit> history = new ArrayList<>();

    public static final String DUPLICATE_FILE_KEY = "error.file.duplicate";
    public static final String UNKNOWN_FILE_KEY = "error.file.unknown";
    public static final String BLANK_COMMIT_MESSAGE_KEY = "error.commit.message.blank";
    public static final String NO_FILES_TO_COMMIT_KEY = "error.commit.files.none";
    public static final String NOTHING_TO_COMMIT_KEY = "error.file.nothing.to.commit";
    public static final String UNCOMMITTED_CHANGES_KEY = "error.branch.uncommitted.changes";
    public static final String MERGE_SAME_BRANCH_KEY = "error.branch.sameBranch";


    public Branch(String name) throws DomainException {
        this.name = Names.requireValid(name);
    }

    public Branch(String name, Branch source) throws DomainException {
        this(name);
        Objects.requireNonNull(source, "source branch cannot be null");
        for (TextFile file : source.files.values()) {
            this.files.put(file.getName(), new TextFile(file));
        }
        this.history.addAll(source.history);
    }

    public boolean hasChangesToCommit() {
        return !status().isEmpty();
    }

    public String getName() {
        return name;
    }

    public Collection<TextFile> getFiles() {
        return files.values().stream()
                .filter(file -> !file.isDeleted())
                .toList();
    }

    public Optional<TextFile> findFile(String fileName) {
        return Optional.ofNullable(files.get(fileName));
    }

    public Optional<TextFile> findDeletedFile(String fileName) {
        return Optional.ofNullable(files.get(fileName)).filter(TextFile::isDeleted);
    }

    public Collection<TextFile> getAllFiles() {
        return Collections.unmodifiableCollection(files.values());
    }

    public boolean containsFile(String fileName) {
        TextFile file = files.get(fileName);
        return file != null && !file.isDeleted();
    }


    public void addFile(TextFile file) throws DomainException {
        Objects.requireNonNull(file, "file cannot be null");
        TextFile existing = files.get(file.getName());
        if (existing != null && !existing.isDeleted()) {
            throw new DomainException(DUPLICATE_FILE_KEY, file.getName());
        }
        files.put(file.getName(), file);
    }

    public void removeFile(String fileName) throws DomainException {
        TextFile file = files.get(fileName);
        if (file == null || file.isDeleted()) {
            throw new DomainException(UNKNOWN_FILE_KEY, fileName);
        }
        if (file.getCommittedContent().isEmpty()) {
            files.remove(fileName);
        } else {
            file.markDeleted();
        }
    }

    public List<FileStatus> status() {
        List<FileStatus> modifiedOrNew = new ArrayList<>();
        List<FileStatus> removals = new ArrayList<>();

        for (TextFile file : files.values()) {
            if (file.isDeleted()) {
                if (file.getDeletionDate().isEmpty()) {
                    removals.add(new FileStatus(file.getName(), FileState.REMOVED));
                }
            } else if (file.getState() != FileState.UNCHANGED) {
                modifiedOrNew.add(new FileStatus(file.getName(), file.getState()));
            }
        }
        List<FileStatus> result = new ArrayList<>(modifiedOrNew);
        result.addAll(removals);
        return Collections.unmodifiableList(result);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        return name.equals(((Branch) o).name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name;
    }

    public List<Commit> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void addCommit(Commit commit) {
        Objects.requireNonNull(commit, "commit cannot be null");
        this.history.add(commit);
    }

    // Commits the saved version of the given files.
    // All or nothing: if the message is blank, no file is given, a file unknown or has nothing to commit, nothing changes
    // Every committed file and the commit itself get the same date
    public Commit commit(String message, Collection<String> fileNames, Instant date) throws DomainException {
        Objects.requireNonNull(message," message cannot be null");
        Objects.requireNonNull(fileNames, "fileNames cannot be null");
        Objects.requireNonNull(date, "date cannot be null");

        if(message.isBlank()) {
            throw new DomainException(BLANK_COMMIT_MESSAGE_KEY);
        }

        Set<String> requested = new LinkedHashSet<>(fileNames);
        if(requested.isEmpty()) {
            throw new DomainException(NO_FILES_TO_COMMIT_KEY);
        }

        List<TextFile> toCommit = new ArrayList<>();
        List<TextFile> removalsToCommit = new ArrayList<>();
        for(String name : requested) {
            TextFile file = files.get(name);
            if (file == null) {
                throw new DomainException(UNKNOWN_FILE_KEY, name);
            }
            if (file.isDeleted()) {
                if (file.getDeletionDate().isPresent()) {
                    throw new DomainException(UNKNOWN_FILE_KEY, name);
                }
                removalsToCommit.add(file);
            } else {
                if (file.getState() == FileState.UNCHANGED) {
                    throw new DomainException(NOTHING_TO_COMMIT_KEY, name);
                }
                toCommit.add(file);
            }
        }

        toCommit.forEach(file -> file.markCommitted(date));
        removalsToCommit.forEach(file -> file.markDeleted(date));
        Commit commit = new Commit(UUID.randomUUID().toString(), message, date, toCommit);
        addCommit(commit);
        return commit;
    }

    public Commit merge(Branch other, String message, Instant timestamp) throws DomainException {
        Objects.requireNonNull(other, "other branch cannot be null");
        Objects.requireNonNull(message, "message cannot be null");
        Objects.requireNonNull(timestamp, "timestamp cannot be null");

        if (message.isBlank()) {
            throw new DomainException(BLANK_COMMIT_MESSAGE_KEY);
        }
        if (hasChangesToCommit()) {
            throw new DomainException(UNCOMMITTED_CHANGES_KEY, name);
        }
        if (other.hasChangesToCommit()) {
            throw new DomainException(UNCOMMITTED_CHANGES_KEY, other.name);
        }
        if (this.equals(other)) {
            throw new DomainException(MERGE_SAME_BRANCH_KEY, name);
        }

        List<TextFile> updatedFiles = new ArrayList<>();

        for (TextFile otherFile : other.files.values()) {
            String fileName = otherFile.getName();
            TextFile thisFile = this.files.get(fileName);

            if (thisFile == null) {
                TextFile copy = new TextFile(otherFile);
                this.files.put(fileName, copy);
                if (!copy.isDeleted()) {
                    updatedFiles.add(copy);
                }
            } else {
                Instant thisDate = thisFile.getLastRelevantDate().orElse(Instant.MIN);
                Instant otherDate = otherFile.getLastRelevantDate().orElse(Instant.MIN);

                if (otherDate.isAfter(thisDate)) {
                    TextFile copy = new TextFile(otherFile);
                    this.files.put(fileName, copy);
                    if (!copy.isDeleted()) {
                        updatedFiles.add(copy);
                    }
                }
            }
        }

        Commit commit = new Commit(UUID.randomUUID().toString(), message, timestamp, updatedFiles);
        addCommit(commit);
        return commit;
    }

    public Commit merge(Branch other) throws DomainException {
        Objects.requireNonNull(other, "other branch cannot be null");
        return merge(other, "Merge branch " + other.getName(), Instant.now());
    }
}
