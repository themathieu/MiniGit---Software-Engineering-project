package ch.supsi.minigit.frontend.model.event;

import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.Objects;

// a GUI action completed, with its outcome
// two events are equal when they carry the same outcome
public final class OperationCompletedEvent extends AbstractEvent {

    private final OperationOutcome outcome;

    public OperationCompletedEvent(Object source, OperationOutcome outcome) {
        super(source);
        this.outcome = Objects.requireNonNull(outcome, "outcome cannot be null");
    }

    public OperationOutcome outcome() {
        return this.outcome;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return this.outcome.equals(((OperationCompletedEvent) other).outcome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.outcome);
    }

    @Override
    public String toString() {
        return "OperationCompletedEvent[outcome=" + this.outcome + "]";
    }
}
