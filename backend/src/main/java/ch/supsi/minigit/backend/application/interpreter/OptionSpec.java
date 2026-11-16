package ch.supsi.minigit.backend.application.interpreter;

import java.util.Objects;
import java.util.regex.Pattern;

public record OptionSpec(String name, boolean takesValue, boolean required) {

    private static final Pattern VALID_NAME = Pattern.compile("--?[A-Za-z][A-Za-z-]*");


    public OptionSpec {
        Objects.requireNonNull(name, "option name must not be null");
        if (!VALID_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("invalid option name: " + name);
        }
        if (required && !takesValue) {
            throw new IllegalArgumentException("a required option must take a value: " + name);
        }
    }

    public static OptionSpec flag(String name) {
        return new OptionSpec(name, false, false);
    }

    public static OptionSpec withValue(String name) {
        return new OptionSpec(name, true, false);
    }

    public static OptionSpec requiredWithValue(String name) {
        return new OptionSpec(name, true, true);
    }
}
