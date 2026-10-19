package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.*;

public final class Branch {

    private final String name;

    private final Map<String, TextFile> files = new LinkedHashMap<>();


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
}
