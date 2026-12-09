package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.interpreter.BuiltInCommands;
import ch.supsi.minigit.backend.business.model.Branch;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

// the commands typed by the user through the real application (no mocks): what GUI and CLI both get
class CommandApplicationOnRealApplicationTest {

    private final RepositoryService repositoryService = new DefaultRepositoryService();
    private final FileService fileService = new DefaultFileService(repositoryService);
    private final VersionControlService versionControlService = new DefaultVersionControlService(repositoryService);
    private final MiniGitApplication application = new MiniGitApplicationImpl(
            repositoryService, fileService, versionControlService,
            mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    private final CommandApplication commands =
            new CommandApplicationImpl(BuiltInCommands.interpreter(fileService, versionControlService));

    private CommandResult run(String line) {
        return commands.execute(line).orElseThrow();
    }

    @Test
    void touchAddsTheFilesAndChangesTheState() {
        application.createRepository();

        CommandResult result = run("touch a.txt b.txt");

        assertTrue(result.outcome().success());
        assertTrue(result.stateChanged());
        assertEquals(List.of("a.txt", "b.txt"), application.listFiles().files().stream().map(f -> f.name()).toList());
    }

    @Test
    void rmRemovesTheFiles() {
        application.createRepository();
        application.addFiles(List.of("a.txt", "b.txt"));

        CommandResult result = run("rm a.txt");

        assertTrue(result.stateChanged());
        assertEquals(List.of("b.txt"), application.listFiles().files().stream().map(f -> f.name()).toList());
    }

    @Test
    void aRefusedCommandKeepsTheErrorAndChangesNothing() {
        application.createRepository();
        application.addFiles(List.of("a.txt"));

        CommandResult result = run("touch a.txt");

        assertEquals("error.file.duplicate", result.outcome().messageKey());
        assertEquals(List.of("a.txt"), result.outcome().parameters());
        assertFalse(result.stateChanged());
    }

    @Test
    void commitRecordsTheSnapshotAndLeavesNothingPending() {
        application.createRepository();
        application.addFiles(List.of("a.txt"));

        CommandResult result = run("commit -m first a.txt");

        assertTrue(result.outcome().success());
        assertTrue(result.stateChanged());
        assertTrue(run("branch -s").output().isEmpty());
    }

    @Test
    void branchStatusListsThePendingFilesAndChangesNothing() {
        application.createRepository();
        application.addFiles(List.of("a.txt", "b.txt"));

        CommandResult result = run("branch -s");

        assertEquals(List.of("a.txt", "b.txt"), result.output());
        assertFalse(result.stateChanged());
    }

    @Test
    void branchListMarksTheCurrentBranchAndChangesNothing() {
        application.createRepository();

        CommandResult result = run("branch -l");

        assertTrue(result.outcome().success());
        assertEquals(List.of("* main"), result.output());
        assertFalse(result.stateChanged());
    }

    @Test
    void branchListAndBranchStatusAreTwoDifferentCommands() {
        application.createRepository();
        application.addFiles(List.of("a.txt"));

        assertEquals(List.of("* main"), run("branch -l").output());
        assertEquals(List.of("a.txt"), run("branch -s").output());
    }

    @Test
    void branchWithBothOptionsOrNoneShowsTheUsage() {
        application.createRepository();

        for (String line : new String[]{"branch", "branch -l -s", "branch -s -l"}) {
            CommandResult result = run(line);

            assertEquals("error.command.usage", result.outcome().messageKey(), line);
            assertEquals(List.of("branch -l | -s | -d BRANCH"), result.outcome().parameters(), line);
        }
    }

    @Test
    void withoutARepositoryTheCommandsAreRefused() {
        assertEquals("error.repository.none", run("touch a.txt").outcome().messageKey());
        assertEquals("error.repository.none", run("branch -s").outcome().messageKey());
        assertEquals("error.repository.none", run("branch -l").outcome().messageKey());
        assertEquals("error.repository.none", run("checkout -b dev").outcome().messageKey());
        assertEquals("error.repository.none", run("checkout main").outcome().messageKey());
    }

    @Test
    void checkoutCreatesAndSwitchesToNewBranch() {
        application.createRepository();
        application.addFiles(List.of("a.txt"));
        application.commit("first", List.of("a.txt"));

        CommandResult result = run("checkout -b dev");

        assertTrue(result.outcome().success());
        assertTrue(result.stateChanged());
        assertEquals(CommandResult.SUCCESS_KEY, result.outcome().messageKey());
        assertEquals(List.of("  main", "* dev"), run("branch -l").output());
    }

    @Test
    void checkoutWithUncommittedChangesIsRefusedAndChangesNothing() {
        application.createRepository();
        application.addFiles(List.of("a.txt"));

        CommandResult result = run("checkout -b dev");

        assertFalse(result.outcome().success());
        assertFalse(result.stateChanged());
        assertEquals("error.branch.uncommitted.changes", result.outcome().messageKey());
        assertEquals(List.of("* main"), run("branch -l").output());
    }

    @Test
    void checkoutSwitchesToAnExistingBranch() {
        application.createRepository();
        run("checkout -b dev");

        CommandResult result = run("checkout main");

        assertTrue(result.outcome().success());
        assertTrue(result.stateChanged());
        assertEquals(CommandResult.SUCCESS_KEY, result.outcome().messageKey());
        assertEquals(List.of("* main", "  dev"), run("branch -l").output());
    }

    @Test
    void checkoutOfAnUnknownBranchIsRefusedAndChangesNothing() {
        application.createRepository();

        CommandResult result = run("checkout nope");

        assertFalse(result.outcome().success());
        assertFalse(result.stateChanged());
        assertEquals("error.branch.unknown", result.outcome().messageKey());
        assertEquals(List.of("nope"), result.outcome().parameters());
        assertEquals(List.of("* main"), run("branch -l").output());
    }

    @Test
    void checkoutWithChangesToCommitIsRefusedAndStaysOnTheCurrentBranch() {
        application.createRepository();
        run("checkout -b dev");
        application.addFiles(List.of("a.txt"));

        CommandResult result = run("checkout main");

        assertFalse(result.outcome().success());
        assertFalse(result.stateChanged());
        assertEquals("error.branch.uncommitted.changes", result.outcome().messageKey());
        assertEquals(List.of("  main", "* dev"), run("branch -l").output());
    }

    @Test
    void checkoutShowsTheFilesOfTheTargetBranch() {
        application.createRepository();
        application.addFiles(List.of("a.txt"));
        application.commit("first", List.of("a.txt"));
        run("checkout -b dev");
        application.addFiles(List.of("b.txt"));
        application.commit("second", List.of("b.txt"));

        run("checkout main");

        assertEquals(List.of(new FileInfo("a.txt")), application.listFiles().files());
    }

    @Test
    void aBlankLineHoldsNoCommand() {
        assertTrue(commands.execute("  ").isEmpty());
    }

    @Test
    void theSynopsesAreTheLinesPrintedByHelp() {
        assertEquals(run("help").output(), commands.commandSynopses());
        assertTrue(commands.commandSynopses().contains("touch FILE..."));
    }

    @Test
    void branchDeleteRemovesABranchThatIsNotTheCurrentOne() {
        application.createRepository();
        run("checkout -b dev");
        run("checkout -b feature");

        CommandResult result = run("branch -d dev");

        assertTrue(result.outcome().success());
        assertTrue(result.stateChanged());
        assertEquals(List.of("  main", "* feature"), run("branch -l").output());
    }

    @Test
    void branchDeleteRefusesMainTheCurrentAndAnUnknownBranch() {
        application.createRepository();
        run("checkout -b dev");

        assertEquals("error.branch.delete.main", run("branch -d main").outcome().messageKey());
        assertEquals("error.branch.delete.current", run("branch -d dev").outcome().messageKey());
        assertEquals("error.branch.unknown", run("branch -d nope").outcome().messageKey());
        assertEquals(List.of("  main", "* dev"), run("branch -l").output());
    }

    @Test
    void mergeIntegratesChangesFromTargetBranchAndChangesState() {
        application.createRepository();
        application.addFiles(List.of("a.txt"));
        application.commit("init", List.of("a.txt"));
        run("checkout -b dev");
        application.addFiles(List.of("b.txt"));
        application.commit("second", List.of("b.txt"));
        run("checkout main");

        CommandResult result = run("merge dev");

        assertTrue(result.outcome().success());
        assertTrue(result.stateChanged());
        assertEquals(List.of("a.txt", "b.txt"), application.listFiles().files().stream().map(FileInfo::name).toList());
    }

    @Test
    void mergeRefusesSameBranchUnknownBranchAndUncommittedChanges() {
        application.createRepository();
        run("checkout -b dev");

        assertEquals(Branch.MERGE_SAME_BRANCH_KEY, run("merge dev").outcome().messageKey());
        assertEquals("error.branch.unknown", run("merge nope").outcome().messageKey());

        application.addFiles(List.of("dirty.txt"));
        assertEquals("error.branch.uncommitted.changes", run("merge main").outcome().messageKey());
    }
}
