package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.interpreter.CommandOutcome;
import ch.supsi.minigit.backend.business.interpreter.CommandService;

import java.util.Objects;
import java.util.Optional;

public class CommandApplicationImpl implements CommandApplication {

    private final CommandService commands;

    public CommandApplicationImpl(CommandService commands) {
        this.commands = Objects.requireNonNull(commands, "commands must not be null");
    }

    @Override
    public Optional<CommandResult> execute(String line) {
        return commands.execute(line).map(CommandApplicationImpl::resultOf);
    }

    private static CommandResult resultOf(CommandOutcome outcome) {
        return new CommandResult(
                new OperationOutcome(outcome.success(), outcome.messageKey(), outcome.parameters()),
                outcome.output(), outcome.clearOutput(), outcome.stateChanged());
    }
}
