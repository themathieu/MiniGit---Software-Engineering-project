package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.BranchListResult;
import ch.supsi.minigit.backend.application.BranchStatusResult;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;
import java.util.Objects;

public class DefaultVersionControlOperations implements VersionControlOperations {

    private final MiniGitApplication backend;
    private final RepositoryStatePublisher state;

    public DefaultVersionControlOperations(MiniGitApplication backend) {
        this.backend = Objects.requireNonNull(backend, "backend cannot be null");
        this.state = null;
    }

    public DefaultVersionControlOperations(MiniGitApplication backend, RepositoryStatePublisher state) {
        this.backend = Objects.requireNonNull(backend, "backend cannot be null");
        this.state = Objects.requireNonNull(state, "state cannot be null");
    }

    @Override
    public OperationOutcome commit(String message, List<String> names) {
        OperationOutcome outcome = this.backend.commit(message, names);
        if (outcome.success() && this.state != null) {
            this.state.publishFiles();
        }
        return outcome;
    }

    @Override
    public BranchStatusResult branchStatus() {
        return this.backend.branchStatus();
    }

    @Override
    public BranchListResult listBranches() {
        return this.backend.listBranches();
    }
}
