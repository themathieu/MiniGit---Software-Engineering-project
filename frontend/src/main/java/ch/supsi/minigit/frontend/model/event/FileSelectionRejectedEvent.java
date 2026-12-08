package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

public final class FileSelectionRejectedEvent extends AbstractEvent {

    private final String currentFileName;

    public FileSelectionRejectedEvent(Object source, String currentFileName) {
        super(source);
        this.currentFileName = Objects.requireNonNull(currentFileName, "currentFileName cannot be null");
    }

    public String currentFileName() {
        return this.currentFileName;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return this.currentFileName.equals(((FileSelectionRejectedEvent) other).currentFileName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.currentFileName);
    }

    @Override
    public String toString() {
        return "FileSelectionRejectedEvent[currentFileName=" + this.currentFileName + "]";
    }
}
