package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

// the repository was created (or loaded) or its current branch changed
// two events are equal when they carry the same data
public final class RepositoryChangedEvent extends AbstractEvent {

    private final boolean active;
    private final String currentBranchName;

    public RepositoryChangedEvent(Object source, boolean active, String currentBranchName) {
        super(source);
        this.active = active;
        this.currentBranchName = Objects.requireNonNull(currentBranchName, "currentBranchName cannot be null");
    }

    public boolean active() {
        return this.active;
    }

    public String currentBranchName() {
        return this.currentBranchName;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        RepositoryChangedEvent that = (RepositoryChangedEvent) other;
        return this.active == that.active && this.currentBranchName.equals(that.currentBranchName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.active, this.currentBranchName);
    }

    @Override
    public String toString() {
        return "RepositoryChangedEvent[active=" + this.active + ", currentBranchName=" + this.currentBranchName + "]";
    }
}