package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;

import java.util.Objects;

// repository actions of the GUI: calls the backend, then publishes what changed
public class RepositoryModel implements RepositoryEventHandler, ApplicationEventHandler {

    private final MiniGitApplication backend;
    private final RepositoryStatePublisher state;
    private final ModelEventPublisher events;

    public RepositoryModel(MiniGitApplication backend, RepositoryStatePublisher state, ModelEventPublisher events) {
        this.backend = Objects.requireNonNull(backend, "backend must not be null");
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public OperationOutcome createRepository() {
        OperationOutcome outcome = this.backend.createRepository();
        this.state.publishAll();
        this.events.publish(new OperationCompletedEvent(outcome));
        return outcome;
    }

    @Override
    public boolean save() {
        // todo: save the repository
        return false;
    }

}
