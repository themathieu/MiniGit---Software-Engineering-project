package ch.supsi.minigit.backend.application;

import java.util.List;
import java.util.Objects;

public record OperationOutcome(boolean success, String messageKey, List<Object> parameters) {

    public OperationOutcome {
        Objects.requireNonNull(messageKey, "messageKey must not be null");
        if (messageKey.isBlank()) {
            throw new IllegalArgumentException("messageKey must not be blank");
        }
        parameters = parameters == null ? List.of() : List.copyOf(parameters);
    }

    public static OperationOutcome success(String messageKey, Object... parameters) {
        return new OperationOutcome(true, messageKey, List.of(parameters));
    }

    public static OperationOutcome error(String messageKey, Object... parameters) {
        return new OperationOutcome(false, messageKey, List.of(parameters));
    }

    public boolean isError() {
        return !success;
    }



}
