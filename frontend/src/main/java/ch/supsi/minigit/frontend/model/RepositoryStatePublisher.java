package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;

import java.util.List;
import java.util.Objects;

// reads the repository state from the backend and publishes it as events
// The frontend keeps no copy of that state: the backend is the only source of truth
public class RepositoryStatePublisher {
    private final MiniGitApplication backend;
    private final ModelEventPublisher events;

    public RepositoryStatePublisher(MiniGitApplication backend, ModelEventPublisher events) {
        this.backend = Objects.requireNonNull(backend, "backend must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    public void publishFiles() {
        this.events.publish(new FilesChangedEvent(this.currentFileNames()));
    }

    // repository fists, then its files
    public void publishAll() {
        this.events.publish(new RepositoryChangedEvent(
                this.backend.hasActiveRepository(),
                this.backend.currentBranchName().orElse("")
        ));
        this.publishFiles();
    }

    private List<String> currentFileNames() {
        try {
            return this.backend.listFiles().stream()
                    .map(TextFile::getName)
                    .toList();
        } catch (DomainException e) {
            // listFiles() without names fails only when no repository is active: then there are no files
            return List.of();
        }
    }
}
