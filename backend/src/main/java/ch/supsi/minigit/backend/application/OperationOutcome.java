package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.exception.MessageParameters;

import java.util.List;
import java.util.Objects;

public record OperationOutcome(boolean success, String messageKey, List<Object> parameters) {

    public OperationOutcome {
        Objects.requireNonNull(messageKey, "messageKey must not be null");
        if (messageKey.isBlank()) {
            throw new IllegalArgumentException("messageKey must not be blank");
        }
        parameters = MessageParameters.copyOf(parameters);
    }

    public static OperationOutcome success(String messageKey, Object... parameters) {
        return new OperationOutcome(true, messageKey, MessageParameters.of(parameters));
    }

    public static OperationOutcome error(String messageKey, Object... parameters) {
        return new OperationOutcome(false, messageKey, MessageParameters.of(parameters));
    }

    public boolean isError() {
        return !success;
    }



}
