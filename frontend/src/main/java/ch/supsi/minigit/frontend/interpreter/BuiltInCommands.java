package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.BranchStatusResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.frontend.interpreter.handlers.HelpCommandHandler;
import ch.supsi.minigit.frontend.model.operation.FileOperations;
import ch.supsi.minigit.frontend.model.operation.VersionControlOperations;
import ch.supsi.minigit.backend.application.BranchListResult;

import java.util.Objects;

import static ch.supsi.minigit.frontend.interpreter.BuiltInCommandsContracts.*;

/* Registers the built-in commands with their handlers.
Used by the composition roots (MainFx, MainCli) and by the tests, so that they all know the same commands.
The handlers use the model operations, never the backend: GUI actions and commands share the same logic. */
public final class BuiltInCommands {

    public static final String CURRENT_BRANCH_MARK = "* ";
    public static final String OTHER_BRANCH_MARK = "  ";

    private BuiltInCommands() {
        // utility class, no instances
    }

    public static void registerAll(CommandRegistry registry, FileOperations files, VersionControlOperations versionControl) {
        Objects.requireNonNull(registry, "registry must not be null");
        Objects.requireNonNull(files, "files must not be null");
        Objects.requireNonNull(versionControl, "versionControl must not be null");

        registry.register(CLEAR_CONTRACT, cmd -> CommandResult.clear());
        registry.register(TOUCH_CONTRACT, cmd -> CommandResult.of(files.addFiles(cmd.arguments())));
        registry.register(RM_CONTRACT, cmd -> CommandResult.of(files.removeFiles(cmd.arguments())));
        registry.register(COMMIT_CONTRACT,
                cmd -> CommandResult.of(versionControl.commit(cmd.optionValue("-m"), cmd.arguments())));
        registry.register(HELP_CONTRACT, new HelpCommandHandler(registry));
        registry.register(BRANCH_CONTRACT, cmd -> branch(cmd, versionControl));
    }

    private static CommandResult branch(ValidatedCommand cmd, VersionControlOperations versionControl) {
        boolean list = cmd.hasOption("-l");
        boolean status = cmd.hasOption("-s");
        if (list == status) {
            return CommandResult.of(OperationOutcome.error(CommandParser.USAGE_KEY, BRANCH_CONTRACT.synopsis()));
        }
        return list ? listBranches(versionControl) : branchStatus(versionControl);
    }

    private static CommandResult listBranches(VersionControlOperations versionControl) {
        BranchListResult result = versionControl.listBranches();
        if (!result.success()) {
            return CommandResult.of(result.error().orElseThrow());
        }
        String current = result.currentBranchName().orElseThrow();
        return CommandResult.success(result.branchNames().stream()
                .map(name -> (name.equals(current) ? CURRENT_BRANCH_MARK : OTHER_BRANCH_MARK) + name)
                .toList());
    }

    private static CommandResult branchStatus(VersionControlOperations versionControl) {
        BranchStatusResult result = versionControl.branchStatus();
        if (!result.success()) {
            return CommandResult.of(result.error().orElseThrow());
        }
        return CommandResult.success(result.pendingFiles().stream()
                .map(PendingFile::name)
                .toList());
    }

    public static CommandInterpreter interpreter(FileOperations files, VersionControlOperations versionControl) {
        CommandRegistry registry = new CommandRegistry();
        registerAll(registry, files, versionControl);
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }
}