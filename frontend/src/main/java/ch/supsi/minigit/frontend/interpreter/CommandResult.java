package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;
import java.util.Objects;

public record CommandResult(OperationOutcome outcome, List<String> output) {

    public static final String SUCCESS_KEY = "command.success";

    public CommandResult {
        Objects.requireNonNull(outcome, "outcome must not be null");
        output = output == null ? List.of() : List.copyOf(output);
    }

    public static CommandResult of(OperationOutcome outcome) {
        return new CommandResult(outcome, List.of());
    }

    public static CommandResult success(List<String> output) {
        return new CommandResult(OperationOutcome.success(SUCCESS_KEY), output);
    }

    public boolean hasOutput() {
        return !output.isEmpty();
    }


}
