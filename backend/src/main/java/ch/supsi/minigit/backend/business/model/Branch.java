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


    public Branch(String name) throws DomainException {
        this.name = Names.requireValid(name);
    }

    public String getName() {
        return name;
    }

    public Collection<TextFile> getFiles() {
        return Collections.unmodifiableCollection(files.values());
    }

    public Optional<TextFile> findFile(String fileName) {
        return Optional.ofNullable(files.get(fileName));
    }

    public boolean containsFile(String fileName) {
        return files.containsKey(fileName);
    }


    public void addFile(TextFile file) throws DomainException {
        Objects.requireNonNull(file, "file cannot be null");
        if (files.containsKey(file.getName())) {
            throw new DomainException(DUPLICATE_FILE_KEY, file.getName());
        }
        files.put(file.getName(), file);
    }

    public void removeFile(String fileName) throws DomainException {
        if (!files.containsKey(fileName)) {
            throw new DomainException(UNKNOWN_FILE_KEY, fileName);
        }
        files.remove(fileName);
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
        for(String name : requested) {
            TextFile file = findFile(name).orElseThrow(() -> new DomainException(UNKNOWN_FILE_KEY, name));
            if(file.getState() == FileState.UNCHANGED) {
                throw new DomainException(NOTHING_TO_COMMIT_KEY, name);
            }
            toCommit.add(file);
        }

        toCommit.forEach(file -> file.markCommitted(date));
        Commit commit = new Commit(UUID.randomUUID().toString(), message, date, toCommit);
        addCommit(commit);
        return commit;
    }

}
