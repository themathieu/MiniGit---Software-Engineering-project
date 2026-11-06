package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.*;

public final class Branch {

    private final String name;

    private final Map<String, TextFile> files = new LinkedHashMap<>();

    private final List<Commit> history = new ArrayList<>();

    public static final String DUPLICATE_FILE_KEY = "error.file.duplicate";

    public static final String UNKNOWN_FILE_KEY = "error.file.unknown";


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

}
