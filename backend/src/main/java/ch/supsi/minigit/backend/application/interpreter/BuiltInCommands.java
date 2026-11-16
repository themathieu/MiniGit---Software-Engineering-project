package ch.supsi.minigit.backend.application.interpreter;

import ch.supsi.minigit.backend.application.BranchStatusResult;
import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.backend.application.interpreter.handlers.HelpCommandHandler;

import java.util.Objects;

import static ch.supsi.minigit.backend.application.interpreter.BuiltInCommandsContracts.*;

/* Registers the built-in commands with their handlers.
Used by the composition roots (MainFx, MainCli) and by the tests, so that they all know the same commands.
The handlers use the operations of MiniGitApplication, the same ones the GUI actions use: GUI and CLI share
the same logic, and the mapping of a domain error to an outcome is not duplicated. */
public final class BuiltInCommands {

    private BuiltInCommands() {
        // utility class, no instances
    }

    public static void registerAll(CommandRegistry registry, MiniGitApplication application) {
        Objects.requireNonNull(registry, "registry must not be null");
        Objects.requireNonNull(application, "application must not be null");

        registry.register(CLEAR_CONTRACT, cmd -> CommandResult.clear());
        registry.register(TOUCH_CONTRACT, cmd -> CommandResult.modification(application.addFiles(cmd.arguments())));
        registry.register(RM_CONTRACT, cmd -> CommandResult.modification(application.removeFiles(cmd.arguments())));
        registry.register(COMMIT_CONTRACT,
                cmd -> CommandResult.modification(application.commit(cmd.optionValue("-m"), cmd.arguments())));
        registry.register(HELP_CONTRACT, new HelpCommandHandler(registry));
        registry.register(BRANCH_CONTRACT, cmd -> {
            if (!cmd.hasOption("-s")) {
                return CommandResult.of(OperationOutcome.error(CommandParser.USAGE_KEY, BRANCH_CONTRACT.synopsis()));
            }
            BranchStatusResult result = application.branchStatus();
            if (!result.success()) {
                return CommandResult.of(result.error().orElseThrow());
            }
            return CommandResult.success(result.pendingFiles().stream()
                    .map(PendingFile::name)
                    .toList());
        });
    }

    public static CommandInterpreter interpreter(MiniGitApplication application) {
        CommandRegistry registry = new CommandRegistry();
        registerAll(registry, application);
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }
}
