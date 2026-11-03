package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.interpreter.CommandInterpreter;
import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;

import java.util.Objects;

// textual commands typed by the user: runs them with the shared interpreter, then publishes what changed
public class CommandModel implements CommandEventHandler {
    private final CommandInterpreter interpreter;
    private final RepositoryStatePublisher state;
    private final ModelEventPublisher events;

    public CommandModel(CommandInterpreter interpreter, RepositoryStatePublisher state, ModelEventPublisher events) {
        this.interpreter = Objects.requireNonNull(interpreter, "interpreter must not be null");
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public void executeCommand(String command) {
        // any command may change the repository or its files (touch, rm, checkout...): publish the state first
        this.interpreter.interpret(command).ifPresent(result -> {
            this.state.publishAll();
            this.events.publish(new CommandExecutedEvent(result));
        });
    }
}
