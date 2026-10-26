package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;
import java.util.Objects;

/* What a command produces: its outcome (success or error), the lines of output to show
 (e.g. help) and whether the output area must be cleared first (clear).
 The output is data, not a translated message. */
public record CommandResult(OperationOutcome outcome, List<String> output, boolean clearOutput) {

    // key of the outcome of a successful command: never shown, a success produces no feedback
    public static final String SUCCESS_KEY = "command.success";

    public CommandResult {
        Objects.requireNonNull(outcome, "outcome must not be null");
        output = output == null ? List.of() : List.copyOf(output);
    }

    public static CommandResult of(OperationOutcome outcome) {
        return new CommandResult(outcome, List.of(), false);
    }

    public static CommandResult success(List<String> output) {
        return new CommandResult(OperationOutcome.success(SUCCESS_KEY), output, false);
    }

    public static CommandResult clear() {
        return new CommandResult(OperationOutcome.success(SUCCESS_KEY), List.of(), true);
    }

    public boolean hasOutput() {
        return !output.isEmpty();
    }

}