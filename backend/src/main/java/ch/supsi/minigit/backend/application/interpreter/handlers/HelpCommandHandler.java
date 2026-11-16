package ch.supsi.minigit.backend.application.interpreter.handlers;

import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.interpreter.*;

import java.util.Objects;

public class HelpCommandHandler implements CommandHandler {

    private final CommandRegistry registry;

    public HelpCommandHandler(CommandRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    @Override
    public CommandResult handle(ValidatedCommand command) {
        return CommandResult.success(registry.contracts().stream()
                .map(CommandContract::synopsis)
                .toList());
    }

}
