package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.operation.CommandOperations;

import java.util.List;
import java.util.Objects;

// textual commands typed by the user: runs them with the interpreter of the backend (shared with the CLI),
// then reports the result. The state changes are published by the operation, before the result
public class CommandModel implements CommandEventHandler {

    private final CommandOperations operations;
    private final ModelEventPublisher events;

    public CommandModel(CommandOperations operations, ModelEventPublisher events) {
        this.operations = Objects.requireNonNull(operations, "operations must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public void executeCommand(String command) {
        this.operations.execute(command)
                .ifPresent(result -> this.events.fireEvent(new CommandExecutedEvent(this, result)));
    }

    @Override
    public List<String> commandSynopses() {
        return this.operations.commandSynopses();
    }

}
