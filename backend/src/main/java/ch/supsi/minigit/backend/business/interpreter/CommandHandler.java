package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exception.DomainException;

/** One per user command. A domain error is thrown, the executor turns it into an error outcome. */
@FunctionalInterface
public interface CommandHandler {
    CommandOutcome handle(ValidatedCommand command) throws DomainException;
}
