package ch.supsi.minigit.backend.application.interpreter;

import ch.supsi.minigit.backend.application.CommandResult;

@FunctionalInterface
public interface CommandHandler {
    CommandResult handle(ValidatedCommand command);
}
