package ch.supsi.minigit.backend.application.interpreter;

import ch.supsi.minigit.backend.application.BranchListResult;
import ch.supsi.minigit.backend.application.BranchStatusResult;
import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.backend.application.interpreter.handlers.HelpCommandHandler;

import java.util.Objects;
import java.util.stream.Stream;

import static ch.supsi.minigit.backend.application.interpreter.BuiltInCommandsContracts.*;

/* Registers the built-in commands with their handlers.
Used by the composition roots (MainFx, MainCli) and by the tests, so that they all know the same commands.
The handlers use the operations of MiniGitApplication, the same ones the GUI actions use: GUI and CLI share
the same logic, and the mapping of a domain error to an outcome is not duplicated. */
public final class BuiltInCommands {

    // prefix of a line of `branch -l`: the current branch is marked, the others are aligned with it
    public static final String CURRENT_BRANCH_MARK = "* ";
    public static final String OTHER_BRANCH_MARK = "  ";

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
        registry.register(BRANCH_CONTRACT, cmd -> branch(cmd, application));
        registry.register(CHECKOUT_CONTRACT, cmd -> checkout(cmd, application));
        registry.register(MERGE_CONTRACT, cmd -> merge(cmd, application));
    }

    // exactly one of -l, -s and -d: none or more than one is a wrong syntax that the contract cannot express
    private static CommandResult branch(ValidatedCommand cmd, MiniGitApplication application) {
        long given = Stream.of("-l", "-s", "-d").filter(cmd::hasOption).count();
        if (given != 1) {
            return CommandResult.of(OperationOutcome.error(CommandParser.USAGE_KEY, BRANCH_CONTRACT.synopsis()));
        }
        if (cmd.hasOption("-d")) {
            return CommandResult.modification(application.deleteBranch(cmd.optionValue("-d")));
        }
        return cmd.hasOption("-l") ? listBranches(application) : branchStatus(application);
    }

    private static CommandResult listBranches(MiniGitApplication application) {
        BranchListResult result = application.listBranches();
        if (!result.success()) {
            return CommandResult.of(result.error().orElseThrow());
        }
        String current = result.currentBranchName().orElseThrow();
        return CommandResult.success(result.branchNames().stream()
                .map(name -> (name.equals(current) ? CURRENT_BRANCH_MARK : OTHER_BRANCH_MARK) + name)
                .toList());
    }

    private static CommandResult branchStatus(MiniGitApplication application) {
        BranchStatusResult result = application.branchStatus();
        if (!result.success()) {
            return CommandResult.of(result.error().orElseThrow());
        }
        return CommandResult.success(result.pendingFiles().stream()
                .map(PendingFile::name)
                .toList());
    }

    public static CommandInterpreter interpreter(MiniGitApplication application) {
        CommandRegistry registry = new CommandRegistry();
        registerAll(registry, application);
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }

    private static CommandResult checkout(ValidatedCommand cmd, MiniGitApplication application) {
        String branchName = cmd.arguments().get(0);
        return CommandResult.modification(cmd.hasOption("-b")
                ? application.createBranch(branchName)
                : application.checkout(branchName));
    }

    private static CommandResult merge(ValidatedCommand cmd, MiniGitApplication application) {
        String branchName = cmd.arguments().get(0);
        return CommandResult.modification(application.merge(branchName));
    }
}
