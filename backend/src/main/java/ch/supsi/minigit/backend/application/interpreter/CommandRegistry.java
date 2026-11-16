package ch.supsi.minigit.backend.application.interpreter;

import java.util.*;

public class CommandRegistry {

    private record Entry(CommandContract contract, CommandHandler handler) {
    }

    private final Map<String, Entry> entries = new HashMap<>();


    public void register(CommandContract contract, CommandHandler handler) {
        Objects.requireNonNull(contract, "contract must not be null");
        Objects.requireNonNull(handler, "handler must not be null");
        if (entries.containsKey(contract.name())) {
            throw new IllegalArgumentException("command handler already registered for: " + contract.name());
        }
        entries.put(contract.name(), new Entry(contract, handler));
    }

    public Optional<CommandHandler> handler(String commandName) {
        return Optional.ofNullable(entries.get(commandName)).map(Entry::handler);
    }

    public Optional<CommandContract> contract(String commandName) {
        return Optional.ofNullable(entries.get(commandName)).map(Entry::contract);
    }

    public List<CommandContract> contracts() {
        return entries.values().stream()
                .map(Entry::contract)
                .sorted(Comparator.comparing(CommandContract::name))
                .toList();
    }
}

