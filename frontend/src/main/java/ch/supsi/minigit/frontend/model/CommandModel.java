package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.interpreter.CommandInterpreter;
import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;

import java.util.Objects;

// textual commands typed by the user: runs them with the shared interpreter, then reports the result.
// The state changes are published by the operations the command handlers call
public class CommandModel implements CommandEventHandler {

    private final CommandInterpreter interpreter;
    private final ModelEventPublisher events;

    public CommandModel(CommandInterpreter interpreter, ModelEventPublisher events) {
        this.interpreter = Objects.requireNonNull(interpreter, "interpreter must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public void executeCommand(String command) {
        this.interpreter.interpret(command)
                .ifPresent(result -> this.events.publish(new CommandExecutedEvent(result)));
    }

}
