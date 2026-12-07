package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.frontend.model.event.RepositoryReplacedEvent;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.FileInfo;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;

import java.util.Objects;

// reads the repository state from the backend and publishes it as events.
// The frontend keeps no copy of that state: the backend is the only source of truth.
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

    // without an active repository the list is empty
    public void publishFiles() {
        this.events.fireEvent(new FilesChangedEvent(this,
                this.backend.listFiles().files().stream().map(FileInfo::name).toList(),
                this.backend.branchStatus().pendingFiles()));
    }

    public void publishReplaced() {
        this.events.fireEvent(new RepositoryReplacedEvent(this));
        this.publishAll();
    }

}
