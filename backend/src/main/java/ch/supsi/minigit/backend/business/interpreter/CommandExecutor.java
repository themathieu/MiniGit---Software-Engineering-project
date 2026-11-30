package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exception.DomainException;

public class CommandExecutor {
    public static final String RUNTIME_ERROR_KEY = "error.command.runtime";
    private final CommandRegistry registry;
    public CommandExecutor(CommandRegistry registry) {
        this.registry = registry;
    }

    public CommandOutcome execute(ValidatedCommand command) {
        CommandHandler handler = this.registry.handler(command.name())
                .orElseThrow(() -> new IllegalArgumentException(
                        "no handler registered for command: " + command.name()));
        try {
            return handler.handle(command);
        } catch (DomainException e) {
            return CommandOutcome.error(e.getMessageKey(), e.getParameters().toArray());
        } catch (RuntimeException e) {
            return CommandOutcome.error(RUNTIME_ERROR_KEY, command.name(), e.getMessage());
        }
    }
}
