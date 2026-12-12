package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.FileState;
import ch.supsi.minigit.backend.business.model.FileStatus;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static ch.supsi.minigit.backend.business.interpreter.BuiltInCommandsContracts.*;

public final class BuiltInCommands {

    // prefix of a line of `branch -l`: the current branch is marked, the others are aligned with it
    public static final String CURRENT_BRANCH_MARK = "* ";
    public static final String OTHER_BRANCH_MARK = "  ";

    // marks of `ls`: new and removed files still to commit, and a file modified since its last commit (-l)
    public static final String NEW_FILE_MARK = "+ ";
    public static final String REMOVED_FILE_MARK = "- ";
    public static final String COMMITTED_FILE_MARK = "  ";
    public static final String UNSAVED_MARK = "*";
    public static final String NEVER_COMMITTED = "-";
    public static final DateTimeFormatter COMMIT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private BuiltInCommands() {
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
        registry.register(HELP_CONTRACT, cmd -> help(registry));
        registry.register(BRANCH_CONTRACT, cmd -> branch(cmd, versionControl));
        registry.register(CHECKOUT_CONTRACT, cmd -> checkout(cmd, versionControl));
        registry.register(MERGE_CONTRACT, cmd -> merge(cmd, versionControl));
        registry.register(LS_CONTRACT, cmd -> list(cmd, files, versionControl));
    }

    public static CommandInterpreter interpreter(FileService files, VersionControlService versionControl) {
        CommandRegistry registry = new CommandRegistry();
        registerAll(registry, files, versionControl);
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }

    // reads the registry when it runs
    private static CommandOutcome help(CommandRegistry registry) {
        return CommandOutcome.success(registry.contracts().stream()
                .map(CommandContract::synopsis)
                .toList());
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

    // the visible files first, then the removals still to commit
    private static CommandOutcome list(ValidatedCommand cmd, FileService files, VersionControlService versionControl)
            throws DomainException {
        boolean details = cmd.hasOption("-l");
        List<String> names = cmd.arguments();
        List<String> removed = versionControl.branchStatus().stream()
                .filter(status -> status.state() == FileState.REMOVED)
                .map(FileStatus::fileName)
                .filter(name -> names.isEmpty() || names.contains(name))
                .toList();
        List<String> visibleNames = names.stream()
                .filter(name -> !removed.contains(name))
                .toList();

        List<String> lines = new ArrayList<>();
        for (TextFile file : visibleFiles(files, names, visibleNames)) {
            lines.add(details ? detailedLine(file) : markOf(file) + file.getName());
        }
        removed.forEach(name -> lines.add(REMOVED_FILE_MARK + name));
        return CommandOutcome.success(lines);
    }

    private static List<TextFile> visibleFiles(FileService files, List<String> names, List<String> visibleNames)
            throws DomainException {
        if (names.isEmpty()) {
            return files.listFiles();
        }
        return visibleNames.isEmpty() ? List.of() : files.listFiles(visibleNames);
    }

    private static String markOf(TextFile file) {
        return file.getState() == FileState.NEW ? NEW_FILE_MARK : COMMITTED_FILE_MARK;
    }

    private static String detailedLine(TextFile file) {
        String unsaved = file.getState() == FileState.MODIFIED ? UNSAVED_MARK : "";
        String date = file.getLastCommitDate().map(COMMIT_DATE_FORMAT::format).orElse(NEVER_COMMITTED);
        return markOf(file) + file.getName() + unsaved + "  " + date;
    }
}
