package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.operation.RepositoryOperations;

import java.util.Objects;

// repository actions of the GUI (new, and later open/save): runs the operation, then reports its outcome
public class RepositoryModel implements RepositoryEventHandler, ApplicationEventHandler, UnsavedChanges {

    private final RepositoryOperations repositories;
    private final ModelEventPublisher events;

    public RepositoryModel(RepositoryOperations repositories, ModelEventPublisher events) {
        this.repositories = Objects.requireNonNull(repositories, "repositories must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public OperationOutcome createRepository() {
        OperationOutcome outcome = this.repositories.createRepository();
        this.events.fireEvent(new OperationCompletedEvent(this, outcome));
        return outcome;
    }

    @Override
    public OperationOutcome createBranch(String branchName) {
        OperationOutcome outcome = this.repositories.createBranch(branchName);
        this.events.fireEvent(new OperationCompletedEvent(this, outcome));
        return outcome;
    }

    @Override
    public boolean save() {
        // todo: save the repository (US#1 / US-E)
        return false;
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.repositories.hasUnsavedChanges();
    }

}
