package ch.supsi.minigit.frontend.interpreter.handlers;

import ch.supsi.minigit.frontend.interpreter.*;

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
