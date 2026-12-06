package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.operation.RepositoryOperations;

import java.util.Objects;

// repository actions of the GUI (new, and later open/save): runs the operation, then reports its outcome
public class RepositoryModel implements RepositoryEventHandler, UnsavedChanges {

    private final RepositoryOperations repositories;
    private final ModelEventPublisher events;

    public RepositoryModel(RepositoryOperations repositories, ModelEventPublisher events) {
        this.repositories = Objects.requireNonNull(repositories, "repositories must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public OperationOutcome createRepository() {
        return report(this.repositories.createRepository());
    }

    @Override
    public OperationOutcome createBranch(String branchName) {
        return report(this.repositories.createBranch(branchName));
    }

    @Override
    public OperationOutcome saveRepository() {
        return report(this.repositories.saveRepository());
    }

    @Override
    public OperationOutcome saveRepositoryAs(String location) {
        return report(this.repositories.saveRepositoryAs(location));
    }

    @Override
    public OperationOutcome openRepository(String location) {
        return report(this.repositories.openRepository(location));
    }

    @Override
    public boolean hasSaveLocation() {
        return this.repositories.hasSaveLocation();
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.repositories.hasUnsavedChanges();
    }

    // the outcome of every action goes to the feedback bar
    private OperationOutcome report(OperationOutcome outcome) {
        this.events.fireEvent(new OperationCompletedEvent(this, outcome));
        return outcome;
    }
}
