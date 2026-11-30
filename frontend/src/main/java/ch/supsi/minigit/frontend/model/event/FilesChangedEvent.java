package ch.supsi.minigit.frontend.model.event;

import ch.supsi.minigit.backend.application.PendingFile;

import java.util.List;
import java.util.Objects;

// the files of the current branch, after an operation that may have changed them
// two events are equal when they carry the same active names and pending files with their change kind
public final class FilesChangedEvent extends AbstractEvent {

    private final List<String> fileNames;
    private final List<PendingFile> pendingFiles;

    public FilesChangedEvent(Object source, List<String> fileNames) {
        this(source, fileNames, List.of());
    }

    public FilesChangedEvent(Object source, List<String> fileNames, List<PendingFile> pendingFiles) {
        super(source);
        this.fileNames = List.copyOf(fileNames);
        this.pendingFiles = List.copyOf(pendingFiles);
    }

    public List<String> fileNames() {
        return this.fileNames;
    }

    public List<PendingFile> pendingFiles() {
        return this.pendingFiles;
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
        return this.fileNames.equals(that.fileNames) && this.pendingFiles.equals(that.pendingFiles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.fileNames, this.pendingFiles);
    }

    @Override
    public String toString() {
        return "FilesChangedEvent[fileNames=" + this.fileNames + ", pendingFiles=" + this.pendingFiles + "]";
    }
}