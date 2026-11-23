package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

// the file shown by the editor changed
// two events are equal when they carry the same name and content
public final class CurrentFileChangedEvent extends AbstractEvent {

    private final String fileName;
    private final String content;

    public CurrentFileChangedEvent(Object source, String fileName, String content) {
        super(source);
        this.fileName = Objects.requireNonNull(fileName, "fileName cannot be null");
        this.content = Objects.requireNonNull(content, "content cannot be null");
    }

    public static CurrentFileChangedEvent none(Object source) {
        return new CurrentFileChangedEvent(source, "", "");
    }

    public String fileName() {
        return this.fileName;
    }

    public String content() {
        return this.content;
    }

    public boolean hasFile() {
        return !this.fileName.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        CurrentFileChangedEvent that = (CurrentFileChangedEvent) other;
        return this.fileName.equals(that.fileName) && this.content.equals(that.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.fileName, this.content);
    }

    @Override
    public String toString() {
        return "CurrentFileChangedEvent[fileName=" + this.fileName + ", content=" + this.content + "]";
    }
}