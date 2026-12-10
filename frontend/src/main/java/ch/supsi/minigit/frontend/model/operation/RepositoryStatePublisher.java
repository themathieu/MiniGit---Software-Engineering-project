package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.*;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryReplacedEvent;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

// reads the repository state from the backend and publishes it as events.
public class RepositoryStatePublisher {

    private final MiniGitApplication backend;
    private final ModelEventPublisher events;

    public RepositoryStatePublisher(MiniGitApplication backend, ModelEventPublisher events) {
        this.backend = Objects.requireNonNull(backend, "backend must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    // repository first, then its files
    public void publishAll() {
        this.events.fireEvent(new RepositoryChangedEvent(this, 
                this.backend.hasActiveRepository(),
                this.backend.currentBranchName().orElse("")));
        this.publishFiles();
    }

    // without an active repository the lists are empty; a failed read is reported, the views keep their state
    public void publishFiles() {
        if (!this.backend.hasActiveRepository()) {
            this.events.fireEvent(new FilesChangedEvent(this, List.of(), List.of()));
            return;
        }
        FileListResult files = this.backend.listFiles();
        BranchStatusResult status = this.backend.branchStatus();
        Optional<OperationOutcome> error = files.error().or(status::error);
        if (error.isPresent()) {
            this.events.fireEvent(new OperationCompletedEvent(this, error.get()));
            return;
        }
        this.events.fireEvent(new FilesChangedEvent(this,
                files.files().stream().map(FileInfo::name).toList(),
                status.pendingFiles()));
    }

    public void publishReplaced() {
        this.events.fireEvent(new RepositoryReplacedEvent(this));
        this.publishAll();
    }

}
