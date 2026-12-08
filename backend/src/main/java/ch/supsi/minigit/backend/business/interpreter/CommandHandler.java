package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exception.DomainException;

// One per user command
@FunctionalInterface
public interface CommandHandler {
    CommandOutcome handle(ValidatedCommand command) throws DomainException;
}
