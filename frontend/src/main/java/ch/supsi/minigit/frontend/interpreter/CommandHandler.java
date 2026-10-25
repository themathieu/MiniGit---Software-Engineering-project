package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;

@FunctionalInterface
public interface CommandHandler {
    CommandResult handle(ValidatedCommand command);
}
