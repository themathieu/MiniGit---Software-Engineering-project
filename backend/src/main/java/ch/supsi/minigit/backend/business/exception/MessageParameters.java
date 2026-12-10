package ch.supsi.minigit.backend.business.exception;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class MessageParameters {

    public static final String NULL_PARAMETER = "a message parameter cannot be null";

    private MessageParameters() {
    }

    public static List<Object> of(Object... parameters) {
        return copyOf(parameters == null ? null : Arrays.asList(parameters));
    }

    public static List<Object> copyOf(List<?> parameters) {
        if (parameters == null) {
            return List.of();
        }
        for (Object parameter : parameters) {
            Objects.requireNonNull(parameter, NULL_PARAMETER);
        }
        return List.copyOf(parameters);
    }
}
