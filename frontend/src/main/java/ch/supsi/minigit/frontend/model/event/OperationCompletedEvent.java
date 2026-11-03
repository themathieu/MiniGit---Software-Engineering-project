package ch.supsi.minigit.frontend.model.event;

import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.Objects;

// a GUI action (new repo, new file) completed, with its outcome
public record OperationCompletedEvent(OperationOutcome outcome) implements ModelEvent {

    public OperationCompletedEvent {
        Objects.requireNonNull(outcome, "outcome cannot be null");
    }
}
