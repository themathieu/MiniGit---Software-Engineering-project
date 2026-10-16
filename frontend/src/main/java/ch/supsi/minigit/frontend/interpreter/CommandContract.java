package ch.supsi.minigit.frontend.interpreter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;


public record CommandContract(String name, List<OptionSpec> options, int minArgs, int maxArgs, boolean acceptsWildcard, String synopsis) {

    public static final int UNLIMITED = Integer.MAX_VALUE;

    private static final Pattern VALID_NAME = Pattern.compile("[a-z][a-z-]*");

    public CommandContract {
        Objects.requireNonNull(name, "command name must not be null");
        if (!VALID_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("invalid command name: " + name);
        }
        options = options == null ? List.of() : List.copyOf(options);
        Set<String> seen = new HashSet<>();
        for (OptionSpec option : options) {
            if (!seen.add(option.name())) {
                throw new IllegalArgumentException("duplicate option " + option.name() + " in " + name);
            }
        }
        if (minArgs < 0 || maxArgs < minArgs) {
            throw new IllegalArgumentException("invalid argument range for " + name + ": " + minArgs + ".." + maxArgs);
        }
        if (acceptsWildcard && maxArgs == 0) {
            throw new IllegalArgumentException("a command without arguments cannot accept wildcards: " + name);
        }
        if (synopsis == null || synopsis.isBlank()) {
            throw new IllegalArgumentException("synopsis must not be blank: " + name);
        }
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public Optional<OptionSpec> option(String optionName) {
        return options.stream().filter(o -> o.name().equals(optionName)).findFirst();
    }

    public List<OptionSpec> requiredOptions() {
        return options.stream().filter(OptionSpec::required).toList();
    }

    public boolean acceptsArgumentCount(int count) {
        return count >= minArgs && count <= maxArgs;
    }

    public static final class Builder {
        private final String name;
        private final List<OptionSpec> options = new ArrayList<>();
        private int minArgs = 0;
        private int maxArgs = 0;
        private boolean acceptsWildcard = false;
        private String synopsis;

        private Builder(String name) {
            this.name = name;
        }

        public Builder option(OptionSpec option) {
            options.add(option);
            return this;
        }

        public Builder arguments(int min, int max) {
            this.minArgs = min;
            this.maxArgs = max;
            return this;
        }

        public Builder acceptsWildcard() {
            this.acceptsWildcard = true;
            return this;
        }

        public Builder synopsis(String synopsis) {
            this.synopsis = synopsis;
            return this;
        }

        public CommandContract build() {
            return new CommandContract(name, options, minArgs, maxArgs, acceptsWildcard, synopsis);
        }
    }
}