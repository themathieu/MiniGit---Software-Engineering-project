package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;
import java.util.Objects;

public class DefaultVersionControlOperations implements VersionControlOperations {

    private final MiniGitApplication backend;

    public DefaultVersionControlOperations(MiniGitApplication backend) {
        this.backend = Objects.requireNonNull(backend, "backend cannot be null");
    }

    @Override
    public OperationOutcome commit(String message, List<String> names) {
        return this.backend.commit(message, names);
    }
}
