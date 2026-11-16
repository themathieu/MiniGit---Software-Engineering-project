package ch.supsi.minigit.frontend.model.event;

import ch.supsi.minigit.backend.application.CommandResult;

import java.util.Objects;

// a textual command was executed by the interpreter with this result
public record CommandExecutedEvent(CommandResult result) implements ModelEvent {

    public CommandExecutedEvent {
        Objects.requireNonNull(result, "result cannot be null");
    }
}
