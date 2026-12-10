package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PersistenceApplication;

import java.util.Objects;

public class DefaultRepositoryOperations implements RepositoryOperations {

    private final MiniGitApplication backend;
    private final PersistenceApplication persistence;
    private final RepositoryStatePublisher state;

    public DefaultRepositoryOperations(MiniGitApplication backend, PersistenceApplication persistence, RepositoryStatePublisher state) {
        this.backend = Objects.requireNonNull(backend, "backend must not be null");
        this.persistence = Objects.requireNonNull(persistence, "persistence must not be null");
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    @Override
    public OperationOutcome createRepository() {
        OperationOutcome outcome = this.backend.createRepository();
        if (outcome.success()) {
            this.state.publishReplaced();
        }
        return outcome;
    }

    @Override
    public OperationOutcome createBranch(String branchName) {
        OperationOutcome outcome = this.backend.createBranch(branchName);
        if (outcome.success()) {
            this.state.publishAll();
        }
        return outcome;
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.persistence.hasUnsavedChanges();
    }

    @Override
    public OperationOutcome saveRepository() {
        return this.persistence.saveRepository();
    }

    @Override
    public OperationOutcome saveRepositoryAs(String location) {
        return this.persistence.saveRepositoryAs(location);
    }

    @Override
    public OperationOutcome openRepository(String location) {
        OperationOutcome outcome = this.persistence.loadRepository(location);
        if (outcome.success()) {
            this.state.publishReplaced();
        }
        return outcome;
    }

    @Override
    public boolean hasSaveLocation() {
        return this.persistence.currentRepositoryLocation().isPresent();
    }

    @Override
    public OperationOutcome checkPersistence() {
        return this.persistence.checkPersistence();
    }
}