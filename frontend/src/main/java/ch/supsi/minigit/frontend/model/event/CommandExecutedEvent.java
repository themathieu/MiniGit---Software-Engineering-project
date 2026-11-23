package ch.supsi.minigit.frontend.model.event;

import ch.supsi.minigit.backend.application.CommandResult;

import java.util.Objects;

// a textual command was executed by the interpreter with this result
// two events are equal when they carry the same result
public final class CommandExecutedEvent extends AbstractEvent {

    private final CommandResult result;

    public CommandExecutedEvent(Object source, CommandResult result) {
        super(source);
        this.result = Objects.requireNonNull(result, "result cannot be null");
    }

    public CommandResult result() {
        return this.result;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return this.result.equals(((CommandExecutedEvent) other).result);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.result);
    }

    @Override
    public String toString() {
        return "CommandExecutedEvent[result=" + this.result + "]";
    }
}
