package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.frontend.interpreter.handlers.HelpCommandHandler;

import java.util.Objects;

import static ch.supsi.minigit.frontend.interpreter.BuiltInCommandsContracts.*;

/* Registers the built-in commands with their handlers.
Used by the composition roots (MainFx, MainCli) and by the tests, so that they all know the same commands. */
public final class BuiltInCommands {

    private BuiltInCommands() {
        // utility class, no instances
    }

    public static void registerAll(CommandRegistry registry, MiniGitApplication backend) {
        Objects.requireNonNull(registry, "registry must not be null");
        Objects.requireNonNull(backend, "backend must not be null");

        registry.register(CLEAR_CONTRACT, cmd -> CommandResult.clear());
        registry.register(TOUCH_CONTRACT, cmd -> CommandResult.of(backend.addFiles(cmd.arguments())));
        registry.register(RM_CONTRACT, cmd -> CommandResult.of(backend.removeFiles(cmd.arguments())));
        registry.register(HELP_CONTRACT, new HelpCommandHandler(registry));
    }

    public static CommandInterpreter interpreter(MiniGitApplication backend) {
        CommandRegistry registry = new CommandRegistry();
        registerAll(registry, backend);
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }
}