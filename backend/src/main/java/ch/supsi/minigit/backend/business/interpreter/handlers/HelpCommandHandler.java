package ch.supsi.minigit.backend.business.interpreter.handlers;

import ch.supsi.minigit.backend.business.interpreter.*;

import java.util.Objects;

public class HelpCommandHandler implements CommandHandler {

    private final CommandRegistry registry;

    public HelpCommandHandler(CommandRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    @Override
    public CommandOutcome handle(ValidatedCommand command) {
        return CommandOutcome.success(registry.contracts().stream()
                .map(CommandContract::synopsis)
                .toList());
    }

}
