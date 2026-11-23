package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.CommandApplication;
import ch.supsi.minigit.backend.application.CommandResult;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

// Adapter between the frontend and the command interpreter of the backend.
// The commands run in the backend, which does not know the events: it only tells whether a command changed
// the state (CommandResult.stateChanged), and then the new state is read from the backend and published
public class DefaultCommandOperations implements CommandOperations {

    private final CommandApplication commands;
    private final RepositoryStatePublisher state;

    public DefaultCommandOperations(CommandApplication commands, RepositoryStatePublisher state) {
        this.commands = Objects.requireNonNull(commands, "commands must not be null");
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    @Override
    public Optional<CommandResult> execute(String line) {
        Optional<CommandResult> result = this.commands.execute(line);
        if (result.filter(CommandResult::stateChanged).isPresent()) {
            this.state.publishAll();
        }
        return result;
    }

    @Override
    public List<String> commandSynopses() {
        return this.commands.commandSynopses();
    }

}
