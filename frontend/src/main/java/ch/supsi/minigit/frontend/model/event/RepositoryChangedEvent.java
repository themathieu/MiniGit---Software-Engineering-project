package ch.supsi.minigit.frontend.model.event;

import java.util.Objects;

// the repository was create (or loaded) or its current branch changed; currentBranchName is "" without a repository
public record RepositoryChangedEvent(boolean active, String currentBranchName) implements ModelEvent {

    public RepositoryChangedEvent {
        Objects.requireNonNull(currentBranchName, "currentBranchName cannot be null");
    }
}
