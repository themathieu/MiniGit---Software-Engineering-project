package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;

public interface CommandHandler {
    OperationOutcome handle(ValidatedCommand command);
}
