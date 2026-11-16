package ch.supsi.minigit.backend.application.interpreter;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ValidatedCommand(
        CommandContract contract,
        Map<String, String> options,
        List<String> arguments
) {
    public ValidatedCommand {
        Objects.requireNonNull(contract);
        options = options == null ? Map.of() : Map.copyOf(options);
        arguments = arguments == null ? List.of() : List.copyOf(arguments);
    }
    public String name() {
        return contract.name();
    }
    public boolean hasOption(String name) {
        return options.containsKey(name);
    }
    public String optionValue(String name) {
        return options.get(name);
    }
}