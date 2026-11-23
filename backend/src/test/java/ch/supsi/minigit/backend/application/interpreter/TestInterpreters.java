package ch.supsi.minigit.backend.application.interpreter;

/**
 * Interpreters for the tests. In production only the composition roots (MainFx, MainCli) build them.
 */
public final class TestInterpreters {

    private TestInterpreters() {
        // utility class, no instances
    }

    // no command registered: every command is "not found"
    public static CommandInterpreter withoutCommands() {
        return with(new CommandRegistry());
    }

    public static CommandInterpreter with(CommandRegistry registry) {
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }
}
