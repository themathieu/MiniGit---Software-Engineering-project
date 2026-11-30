package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.interpreter.CommandOutcome;

import java.util.List;
import java.util.Objects;

/* What a textual command produces: its outcome (success or error),
 the lines of output to show (help), whether the output area must be cleared first (clear) and
 whether the command changed the repository state, so that the client knows it must refresh what it shows.
 The output is data, not a translated message. */
public record CommandResult(OperationOutcome outcome, List<String> output, boolean clearOutput, boolean stateChanged) {

    // key of the outcome of a successful command
    public static final String SUCCESS_KEY = CommandOutcome.SUCCESS_KEY;

    public CommandResult {
        Objects.requireNonNull(outcome, "outcome must not be null");
        output = output == null ? List.of() : List.copyOf(output);
    }

    // an outcome that changes nothing: an error or a read-only command
    public static CommandResult of(OperationOutcome outcome) {
        return new CommandResult(outcome, List.of(), false, false);
    }

    // the outcome of a command that modifies the repository: the state changed only if it succeeded
    public static CommandResult modification(OperationOutcome outcome) {
        Objects.requireNonNull(outcome, "outcome must not be null");
        return new CommandResult(outcome, List.of(), false, outcome.success());
    }

    public static CommandResult success(List<String> output) {
        return new CommandResult(OperationOutcome.success(SUCCESS_KEY), output, false, false);
    }

    public static CommandResult clear() {
        return new CommandResult(OperationOutcome.success(SUCCESS_KEY), List.of(), true, false);
    }

    public boolean hasOutput() {
        return !output.isEmpty();
    }

}
