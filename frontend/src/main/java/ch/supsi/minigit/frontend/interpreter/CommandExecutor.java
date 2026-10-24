package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;

public class CommandExecutor {
    public static final String UNKNOWN_COMMAND_KEY = "error.command.unknown";
    public static final String RUNTIME_ERROR_KEY = "error.command.runtime";
    private final CommandRegistry registry;
    public CommandExecutor(CommandRegistry registry) {
        this.registry = registry;
    }
    public OperationOutcome execute(ValidatedCommand command) {
        CommandHandler handler = this.registry.handler(command.name())
                .orElseThrow(() -> new IllegalArgumentException(
                        "no handler registered for command: " + command.name()));
        try {
            return handler.handle(command);
        } catch (RuntimeException e) {
            return OperationOutcome.error(RUNTIME_ERROR_KEY, command.name(), e.getMessage());
        }
    }


}
