package ch.supsi.minigit.frontend.interpreter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CommandRegistry {
    private final Map<String, CommandHandler> handlers = new HashMap<>();

    public void register(String commandName, CommandHandler handler) {
        if (handlers.containsKey(commandName)) {
            throw new IllegalArgumentException("handler already registered for: " + commandName);
        }
        handlers.put(commandName, handler);
    }
    public Optional<CommandHandler> handler(String commandName) {
        return Optional.ofNullable(handlers.get(commandName));
    }
}
