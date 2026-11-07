package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.operation.VersionControlOperations;

import java.util.List;
import java.util.Objects;

public class VersionControlModel implements VersionControlEventHandler {

    private final VersionControlOperations versionControl;
    private final ModelEventPublisher events;

    public VersionControlModel(VersionControlOperations versionControl, ModelEventPublisher events) {
        this.versionControl = Objects.requireNonNull(versionControl, "versionControl must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public OperationOutcome commit(String message, List<String> fileNames) {
        OperationOutcome outcome = this.versionControl.commit(message, fileNames);
        this.events.publish(new OperationCompletedEvent(outcome));
        return outcome;
    }
}
