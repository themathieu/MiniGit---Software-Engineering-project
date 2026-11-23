package ch.supsi.minigit.frontend.model.event;

import java.util.List;
import java.util.Objects;

// the files of the current branch, after an operation that may have changed them
// two events are equal when they carry the same names
public final class FilesChangedEvent extends AbstractEvent {

    private final List<String> fileNames;
    private final List<String> uncommittedFileNames;

    public FilesChangedEvent(Object source, List<String> fileNames) {
        this(source, fileNames, List.of());
    }

    public FilesChangedEvent(Object source, List<String> fileNames, List<String> uncommittedFileNames) {
        super(source);
        this.fileNames = List.copyOf(fileNames);
        this.uncommittedFileNames = List.copyOf(uncommittedFileNames);
    }

    public List<String> fileNames() {
        return this.fileNames;
    }

    public List<String> uncommittedFileNames() {
        return this.uncommittedFileNames;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        FilesChangedEvent that = (FilesChangedEvent) other;
        return this.fileNames.equals(that.fileNames) && this.uncommittedFileNames.equals(that.uncommittedFileNames);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.fileNames, this.uncommittedFileNames);
    }

    @Override
    public String toString() {
        return "FilesChangedEvent[fileNames=" + this.fileNames + ", uncommittedFileNames=" + this.uncommittedFileNames + "]";
    }
}