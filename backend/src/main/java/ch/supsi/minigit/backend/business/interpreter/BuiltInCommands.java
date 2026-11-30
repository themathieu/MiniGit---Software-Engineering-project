package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.interpreter.handlers.HelpCommandHandler;
import ch.supsi.minigit.backend.business.model.FileStatus;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static ch.supsi.minigit.backend.business.interpreter.BuiltInCommandsContracts.*;

/* Registers the built-in commands with their handlers.
Used by the composition roots (MainFx, MainCli) and by the tests, so that they all know the same commands.
The handlers use the business services, the same ones the application layer uses for the GUI actions: GUI and CLI
share the same logic. A domain error is not caught here: the executor turns it into an error outcome. */
public final class BuiltInCommands {

    // prefix of a line of `branch -l`: the current branch is marked, the others are aligned with it
    public static final String CURRENT_BRANCH_MARK = "* ";
    public static final String OTHER_BRANCH_MARK = "  ";

    private BuiltInCommands() {
        // utility class, no instances
    }

    public static void registerAll(CommandRegistry registry, FileService files, VersionControlService versionControl) {
        Objects.requireNonNull(registry, "registry must not be null");
        Objects.requireNonNull(files, "files must not be null");
        Objects.requireNonNull(versionControl, "versionControl must not be null");

        registry.register(CLEAR_CONTRACT, cmd -> CommandOutcome.clear());
        registry.register(TOUCH_CONTRACT, cmd -> {
            files.addFiles(cmd.arguments());
            return CommandOutcome.modification();
        });
        registry.register(RM_CONTRACT, cmd -> {
            files.removeFiles(cmd.arguments());
            return CommandOutcome.modification();
        });
        registry.register(COMMIT_CONTRACT, cmd -> {
            versionControl.commit(cmd.optionValue("-m"), cmd.arguments());
            return CommandOutcome.modification();
        });
        registry.register(HELP_CONTRACT, new HelpCommandHandler(registry));
        registry.register(BRANCH_CONTRACT, cmd -> branch(cmd, versionControl));
        registry.register(CHECKOUT_CONTRACT, cmd -> checkout(cmd, versionControl));
        registry.register(MERGE_CONTRACT, cmd -> merge(cmd, versionControl));
    }

    public static CommandInterpreter interpreter(FileService files, VersionControlService versionControl) {
        CommandRegistry registry = new CommandRegistry();
        registerAll(registry, files, versionControl);
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }

    // exactly one of -l, -s and -d: none or more than one is a wrong syntax that the contract cannot express
    private static CommandOutcome branch(ValidatedCommand cmd, VersionControlService versionControl) throws DomainException {
        long given = Stream.of("-l", "-s", "-d").filter(cmd::hasOption).count();
        if (given != 1) {
            return CommandOutcome.error(CommandParser.USAGE_KEY, BRANCH_CONTRACT.synopsis());
        }
        if (cmd.hasOption("-d")) {
            versionControl.deleteBranch(cmd.optionValue("-d"));
            return CommandOutcome.modification();
        }
        return cmd.hasOption("-l") ? listBranches(versionControl) : branchStatus(versionControl);
    }

    private static CommandOutcome listBranches(VersionControlService versionControl) throws DomainException {
        List<String> names = versionControl.listBranches();
        String current = versionControl.currentBranchName();
        return CommandOutcome.success(names.stream()
                .map(name -> (name.equals(current) ? CURRENT_BRANCH_MARK : OTHER_BRANCH_MARK) + name)
                .toList());
    }

    private static CommandOutcome branchStatus(VersionControlService versionControl) throws DomainException {
        return CommandOutcome.success(versionControl.branchStatus().stream()
                .map(FileStatus::fileName)
                .toList());
    }

    private static CommandOutcome checkout(ValidatedCommand cmd, VersionControlService versionControl) throws DomainException {
        String branchName = cmd.arguments().get(0);
        if (cmd.hasOption("-b")) {
            versionControl.createBranch(branchName);
        } else {
            versionControl.checkout(branchName);
        }
        return CommandOutcome.modification();
    }

    private static CommandOutcome merge(ValidatedCommand cmd, VersionControlService versionControl) throws DomainException {
        versionControl.merge(cmd.arguments().get(0));
        return CommandOutcome.modification();
    }
}
