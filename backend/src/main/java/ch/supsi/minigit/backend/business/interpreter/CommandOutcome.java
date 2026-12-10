package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exception.MessageParameters;
import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.List;
import java.util.Objects;

/**
 * What a textual command produces, as the business layer sees it: success or error with a message key and
 * parameters (never user-facing text), the lines of output to show (help, branch -l), whether the output area
 * must be cleared first (clear) and whether the command changed the repository, so that the client knows it
 * must refresh what it shows. The application layer turns it into its own DTO.
 */
public record CommandOutcome(boolean success, String messageKey, List<Object> parameters,
                             List<String> output, boolean clearOutput, boolean stateChanged) {

    public static final String SUCCESS_KEY = "command.success";

    public CommandOutcome {
        Objects.requireNonNull(messageKey, "messageKey must not be null");
        if (messageKey.isBlank()) {
            throw new IllegalArgumentException("messageKey must not be blank");
        }
        if (stateChanged && !success) {
            throw new IllegalArgumentException("a failed command cannot change the state");
        }
        parameters = MessageParameters.copyOf(parameters);
        output = output == null ? List.of() : List.copyOf(output);
    }

    // a command that modifies the repository and succeeded
    public static CommandOutcome modification() {
        return new CommandOutcome(true, SUCCESS_KEY, List.of(), List.of(), false, true);
    }

    // a read-only command that succeeded, with the lines to show
    public static CommandOutcome success(List<String> output) {
        return new CommandOutcome(true, SUCCESS_KEY, List.of(), output, false, false);
    }

    public static CommandOutcome clear() {
        return new CommandOutcome(true, SUCCESS_KEY, List.of(), List.of(), true, false);
    }

    public static CommandOutcome error(String messageKey, Object... parameters) {
        return new CommandOutcome(false, messageKey, MessageParameters.of(parameters), List.of(), false, false);
    }

    public static CommandOutcome errorOf(DomainException e) {
        return error(e.getMessageKey(), e.getParameters().toArray());
    }

    public boolean hasOutput() {
        return !output.isEmpty();
    }
}
