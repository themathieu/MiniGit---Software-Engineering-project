package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.FileContentResult;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;
import java.util.Objects;

public class DefaultFileOperations implements FileOperations {

    private final MiniGitApplication backend;
    private final RepositoryStatePublisher state;

    public DefaultFileOperations(MiniGitApplication backend, RepositoryStatePublisher state) {
        this.backend = Objects.requireNonNull(backend, "backend must not be null");
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    @Override
    public OperationOutcome addFiles(List<String> names) {
        return this.publishFilesIfSuccessful(this.backend.addFiles(names));
    }

    @Override
    public OperationOutcome removeFiles(List<String> names) {
        return this.publishFilesIfSuccessful(this.backend.removeFiles(names));
    }

    @Override
    public FileContentResult readFile(String name) {
        return this.backend.getFileContent(name);
    }

    @Override
    public OperationOutcome saveFile(String name, String content) {
        return this.publishFilesIfSuccessful(this.backend.saveFileContent(name, content));
    }

    // the backend operations are all-or-nothing: after an error the files did not change, so there is nothing to publish
    private OperationOutcome publishFilesIfSuccessful(OperationOutcome outcome) {
        if (outcome.success()) {
            this.state.publishFiles();
        }
        return outcome;
    }

}
