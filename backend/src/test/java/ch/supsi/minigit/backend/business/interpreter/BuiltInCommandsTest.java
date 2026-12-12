package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.FileState;
import ch.supsi.minigit.backend.business.model.FileStatus;
import ch.supsi.minigit.backend.business.model.TextFile;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuiltInCommandsTest {

    // the handlers only forward to the services: a mock is enough, and needs no real repository
    private final FileService files = mock(FileService.class);
    private final VersionControlService versionControl = mock(VersionControlService.class);
    private final CommandInterpreter interpreter = BuiltInCommands.interpreter(files, versionControl);

    private CommandOutcome run(String line) {
        return interpreter.execute(line).orElseThrow();
    }

    @Test
    void registerBranchCheckoutClearCommitHelpRmAndTouch() {
        CommandRegistry registry = new CommandRegistry();

        BuiltInCommands.registerAll(registry, files, versionControl);

        assertEquals(List.of("branch", "checkout", "clear", "commit", "help", "ls", "merge", "rm", "touch"),
                registry.contracts().stream().map(CommandContract::name).toList());
    }

    @Test
    void rejectsANullRegistryOrService() {
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(null, files, versionControl));
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(new CommandRegistry(), null, versionControl));
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(new CommandRegistry(), files, null));
    }

    @Test
    void clearAsksToClearTheOutputArea() {
        CommandOutcome result = run("clear");

        assertTrue(result.success());
        assertTrue(result.clearOutput());
        verifyNoInteractions(files, versionControl);
    }

    @Test
    void helpListsTheSynopsisOfTheBuiltInCommands() {
        CommandOutcome result = run("help");

        assertEquals(List.of("branch -l | -s | -d BRANCH", "checkout [-b] BRANCH", "clear", "commit -m \"message\" FILE...", "help", "ls [-l] FILE...", "merge BRANCH", "rm FILE...", "touch FILE..."), result.output());
        verifyNoInteractions(files, versionControl);
    }

    @Test
    void helpContractHasNoOptionsAndNoArguments() {
        CommandContract contract = BuiltInCommandsContracts.HELP_CONTRACT;

        assertEquals("help", contract.name());
        assertTrue(contract.options().isEmpty());
        assertEquals(0, contract.minArgs());
        assertEquals(0, contract.maxArgs());
        assertEquals("help", contract.synopsis());
    }

    @Test
    void helpAlsoListsACommandRegisteredAfterTheBuiltInOnes() {
        CommandRegistry registry = new CommandRegistry();
        BuiltInCommands.registerAll(registry, files, versionControl);
        registry.register(CommandContract.builder("zap").synopsis("zap").build(), cmd -> CommandOutcome.clear());

        CommandOutcome result = TestInterpreters.with(registry).execute("help").orElseThrow();

        assertEquals(10, result.output().size());
        assertEquals("zap", result.output().getLast());
    }

    // the point is that the typed arguments reach the services unchanged, in order

    @Test
    void touchPassesTheArgumentsToTheFileServiceAndChangesTheState() throws DomainException {
        CommandOutcome result = run("touch a.txt b.txt");

        assertTrue(result.success());
        assertTrue(result.stateChanged());
        assertFalse(result.hasOutput());
        verify(files).addFiles(List.of("a.txt", "b.txt"));
    }

    @Test
    void rmPassesTheArgumentsToTheFileServiceAndChangesTheState() throws DomainException {
        CommandOutcome result = run("rm a.txt b.txt");

        assertTrue(result.success());
        assertTrue(result.stateChanged());
        assertFalse(result.hasOutput());
        verify(files).removeFiles(List.of("a.txt", "b.txt"));
    }

    @Test
    void commitPassesTheMessageAndTheFilesToTheVersionControlService() throws DomainException {
        CommandOutcome result = run("commit -m \"first version\" a.txt b.txt");

        assertTrue(result.success());
        assertTrue(result.stateChanged());
        assertFalse(result.hasOutput());
        verify(versionControl).commit("first version", List.of("a.txt", "b.txt"));
    }

    @Test
    void commitLetsTheDomainRejectAnEmptyMessage() throws DomainException {
        run("commit -m \"\" a.txt");

        verify(versionControl).commit("", List.of("a.txt"));
    }

    // a refusal of the domain keeps its key and parameters and changes nothing

    @Test
    void aRefusedTouchRmOrCommitKeepsTheDomainErrorAndReportsNoChangeOfState() throws DomainException {
        doThrow(new DomainException("error.file.duplicate", "a.txt")).when(files).addFiles(List.of("a.txt"));
        doThrow(new DomainException("error.file.unknown", "a.txt")).when(files).removeFiles(List.of("a.txt"));
        doThrow(new DomainException("error.repository.none")).when(versionControl).commit("first", List.of("a.txt"));

        CommandOutcome touch = run("touch a.txt");
        CommandOutcome rm = run("rm a.txt");
        CommandOutcome commit = run("commit -m first a.txt");

        assertEquals("error.file.duplicate", touch.messageKey());
        assertEquals(List.of("a.txt"), touch.parameters());
        assertEquals("error.file.unknown", rm.messageKey());
        assertEquals("error.repository.none", commit.messageKey());
        for (CommandOutcome refused : List.of(touch, rm, commit)) {
            assertFalse(refused.success());
            assertFalse(refused.stateChanged());
        }
    }

    @Test
    void rmContractTakesOneOrMoreFilesAndNoOptions() {
        assertEquals("rm", BuiltInCommandsContracts.RM_CONTRACT.name());
        assertTrue(BuiltInCommandsContracts.RM_CONTRACT.options().isEmpty());
        assertEquals(1, BuiltInCommandsContracts.RM_CONTRACT.minArgs());
        assertEquals(CommandContract.UNLIMITED, BuiltInCommandsContracts.RM_CONTRACT.maxArgs());
        assertEquals("rm FILE...", BuiltInCommandsContracts.RM_CONTRACT.synopsis());
    }

    @Test
    void commitWithWrongSyntaxShowsTheUsageAndCommitsNothing() {
        for (String line : new String[]{"commit a.txt", "commit -m \"msg\"", "commit -m", "commit -x \"msg\" a.txt"}) {
            CommandOutcome result = run(line);

            assertEquals(CommandParser.USAGE_KEY, result.messageKey());
            assertEquals(List.of("commit -m \"message\" FILE..."), result.parameters());
        }
        verifyNoInteractions(files, versionControl);
    }

    @Test
    void commitContractRequiresTheMessageOptionAndOneOrMoreFiles() {
        CommandContract contract = BuiltInCommandsContracts.COMMIT_CONTRACT;

        assertEquals("commit", contract.name());
        assertEquals(List.of(new OptionSpec("-m", true, true)), contract.options());
        assertEquals(1, contract.minArgs());
        assertEquals(CommandContract.UNLIMITED, contract.maxArgs());
        assertEquals("commit -m \"message\" FILE...", contract.synopsis());
    }

    @Test
    void branchContractTakesOptionsLSAndDAndNoArguments() {
        CommandContract contract = BuiltInCommandsContracts.BRANCH_CONTRACT;

        assertEquals("branch", contract.name());
        assertEquals(List.of(OptionSpec.flag("-l"), OptionSpec.flag("-s"), OptionSpec.withValue("-d")), contract.options());
        assertEquals(0, contract.minArgs());
        assertEquals(0, contract.maxArgs());
        assertEquals("branch -l | -s | -d BRANCH", contract.synopsis());
    }

    @Test
    void branchStatusPrintsThePendingFilesOnePerLineAndChangesNothing() throws DomainException {
        when(versionControl.branchStatus()).thenReturn(List.of(
                new FileStatus("a.txt", FileState.NEW),
                new FileStatus("b.txt", FileState.MODIFIED)));

        CommandOutcome result = run("branch -s");

        assertTrue(result.success());
        assertEquals(List.of("a.txt", "b.txt"), result.output());
        assertFalse(result.clearOutput());
        assertFalse(result.stateChanged());
        verify(versionControl, never()).listBranches();
    }

    @Test
    void branchStatusWithNothingPendingProducesAnEmptyOutput() throws DomainException {
        when(versionControl.branchStatus()).thenReturn(List.of());

        CommandOutcome result = run("branch -s");

        assertTrue(result.success());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchStatusKeepsTheDomainError() throws DomainException {
        when(versionControl.branchStatus()).thenThrow(new DomainException("error.repository.none"));

        CommandOutcome result = run("branch -s");

        assertFalse(result.success());
        assertEquals("error.repository.none", result.messageKey());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchListPrintsTheBranchesOnePerLineMarkingTheCurrentOne() throws DomainException {
        when(versionControl.listBranches()).thenReturn(List.of("main", "dev", "feature"));
        when(versionControl.currentBranchName()).thenReturn("dev");

        CommandOutcome result = run("branch -l");

        assertTrue(result.success());
        assertEquals(List.of("  main", "* dev", "  feature"), result.output());
        assertFalse(result.stateChanged());
        verify(versionControl, never()).branchStatus();
    }

    @Test
    void branchListKeepsTheDomainError() throws DomainException {
        when(versionControl.listBranches()).thenThrow(new DomainException("error.repository.none"));

        CommandOutcome result = run("branch -l");

        assertFalse(result.success());
        assertEquals("error.repository.none", result.messageKey());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchDeleteDeletesTheGivenBranchAndChangesTheState() throws DomainException {
        CommandOutcome result = run("branch -d dev");

        assertTrue(result.success());
        assertTrue(result.stateChanged());
        verify(versionControl).deleteBranch("dev");
    }

    @Test
    void aRefusedDeleteKeepsTheDomainErrorAndChangesNothing() throws DomainException {
        doThrow(new DomainException("error.branch.delete.current", "dev")).when(versionControl).deleteBranch("dev");

        CommandOutcome result = run("branch -d dev");

        assertFalse(result.success());
        assertFalse(result.stateChanged());
        assertEquals("error.branch.delete.current", result.messageKey());
        assertEquals(List.of("dev"), result.parameters());
    }

    @Test
    void branchWithWrongSyntaxShowsTheUsageAndCallsNothing() {
        for (String line : new String[]{"branch", "branch -s extra", "branch -l extra", "branch -l -s",
                "branch -s -l", "branch -l -l", "branch -x", "branch foo",
                "branch -d", "branch -d dev -l", "branch -s -d dev", "branch -d dev extra"}) {
            CommandOutcome result = run(line);

            assertEquals(CommandParser.USAGE_KEY, result.messageKey(), line);
            assertEquals(List.of("branch -l | -s | -d BRANCH"), result.parameters(), line);
        }
        verifyNoInteractions(files, versionControl);
    }

    // the client refreshes what it shows only after a command that modified the repository

    @Test
    void helpClearAndBranchListAndStatusReportNoChangeOfState() throws DomainException {
        when(versionControl.branchStatus()).thenReturn(List.of());
        when(versionControl.listBranches()).thenReturn(List.of("main"));
        when(versionControl.currentBranchName()).thenReturn("main");

        assertFalse(run("branch -l").stateChanged());
        assertFalse(run("help").stateChanged());
        assertFalse(run("clear").stateChanged());
        assertFalse(run("branch -s").stateChanged());
    }

    @Test
    void checkoutContractHasTheOptionalFlagBAndOneArgument() {
        CommandContract contract = BuiltInCommandsContracts.CHECKOUT_CONTRACT;

        assertEquals("checkout", contract.name());
        assertEquals(List.of(OptionSpec.flag("-b")), contract.options());
        assertEquals(1, contract.minArgs());
        assertEquals(1, contract.maxArgs());
        assertEquals("checkout [-b] BRANCH", contract.synopsis());
    }

    @Test
    void checkoutWithoutBSwitchesToTheExistingBranchAndChangesTheState() throws DomainException {
        CommandOutcome result = run("checkout dev");

        assertTrue(result.success());
        assertTrue(result.stateChanged());
        verify(versionControl).checkout("dev");
        verify(versionControl, never()).createBranch(any());
    }

    @Test
    void checkoutWithBCreatesTheBranchAndChangesTheState() throws DomainException {
        CommandOutcome result = run("checkout -b dev");

        assertTrue(result.success());
        assertTrue(result.stateChanged());
        assertFalse(result.hasOutput());
        verify(versionControl).createBranch("dev");
        verify(versionControl, never()).checkout(any());
    }

    @Test
    void aRefusedCheckoutKeepsTheDomainErrorAndReportsNoChangeOfState() throws DomainException {
        doThrow(new DomainException("error.branch.unknown", "dev")).when(versionControl).checkout("dev");
        doThrow(new DomainException("error.branch.duplicate", "dev")).when(versionControl).createBranch("dev");

        CommandOutcome plain = run("checkout dev");
        CommandOutcome creating = run("checkout -b dev");

        assertEquals("error.branch.unknown", plain.messageKey());
        assertEquals("error.branch.duplicate", creating.messageKey());
        for (CommandOutcome refused : List.of(plain, creating)) {
            assertFalse(refused.success());
            assertFalse(refused.stateChanged());
            assertEquals(List.of("dev"), refused.parameters());
        }
    }

    @Test
    void checkoutWithWrongSyntaxShowsTheUsageAndCallsNothing() {
        for (String line : new String[]{"checkout", "checkout -b", "checkout dev main", "checkout -b dev extra", "checkout -x dev"}) {
            CommandOutcome result = run(line);

            assertEquals(CommandParser.USAGE_KEY, result.messageKey(), line);
            assertEquals(List.of("checkout [-b] BRANCH"), result.parameters(), line);
        }
        verifyNoInteractions(files, versionControl);
    }

    @Test
    void mergeContractRequiresExactlyOneArgument() {
        CommandContract contract = BuiltInCommandsContracts.MERGE_CONTRACT;

        assertEquals("merge", contract.name());
        assertTrue(contract.options().isEmpty());
        assertEquals(1, contract.minArgs());
        assertEquals(1, contract.maxArgs());
        assertEquals("merge BRANCH", contract.synopsis());
    }

    @Test
    void mergePassesTheBranchNameToTheVersionControlServiceAndChangesTheState() throws DomainException {
        CommandOutcome result = run("merge dev");

        assertTrue(result.success());
        assertTrue(result.stateChanged());
        assertFalse(result.hasOutput());
        verify(versionControl).merge("dev");
    }

    @Test
    void aRefusedMergeKeepsTheDomainErrorAndReportsNoChangeOfState() throws DomainException {
        doThrow(new DomainException("error.branch.unknown", "dev")).when(versionControl).merge("dev");

        CommandOutcome result = run("merge dev");

        assertFalse(result.success());
        assertFalse(result.stateChanged());
        assertEquals("error.branch.unknown", result.messageKey());
    }

    @Test
    void mergeWithWrongSyntaxShowsTheUsageAndCallsNothing() {
        for (String line : new String[]{"merge", "merge dev main", "merge -x dev"}) {
            CommandOutcome result = run(line);

            assertEquals(CommandParser.USAGE_KEY, result.messageKey(), line);
            assertEquals(List.of("merge BRANCH"), result.parameters(), line);
        }
        verifyNoInteractions(files, versionControl);
    }

    private static final Instant COMMIT = Instant.parse("2026-12-07T09:30:00Z");

    private static TextFile committed(String name) throws DomainException {
        return TextFile.restore(name, "a", "a", COMMIT, COMMIT, false, null);
    }

    private static TextFile modified(String name) throws DomainException {
        return TextFile.restore(name, "b", "a", COMMIT, COMMIT, false, null);
    }

    private static TextFile added(String name) throws DomainException {
        return TextFile.restore(name, "", null, COMMIT, null, false, null);
    }

    @Test
    void lsPrintsTheFilesMarkingTheNewOnesAndTheRemovalsToCommit() throws DomainException {
        when(files.listFiles()).thenReturn(List.of(committed("a.txt"), modified("b.txt"), added("c.txt")));
        when(versionControl.branchStatus()).thenReturn(List.of(
                new FileStatus("b.txt", FileState.MODIFIED),
                new FileStatus("c.txt", FileState.NEW),
                new FileStatus("d.txt", FileState.REMOVED)));

        CommandOutcome result = run("ls");

        assertTrue(result.success());
        assertEquals(List.of("  a.txt", "  b.txt", "+ c.txt", "- d.txt"), result.output());
        assertFalse(result.stateChanged());
    }

    @Test
    void lsLongAddsTheUnsavedMarkAndTheDateOfTheLastCommit() throws DomainException {
        when(files.listFiles()).thenReturn(List.of(committed("a.txt"), modified("b.txt"), added("c.txt")));
        when(versionControl.branchStatus()).thenReturn(List.of(new FileStatus("d.txt", FileState.REMOVED)));
        String date = BuiltInCommands.COMMIT_DATE_FORMAT.format(COMMIT);

        CommandOutcome result = run("ls -l");

        assertEquals(List.of("  a.txt  " + date, "  b.txt*  " + date, "+ c.txt  -", "- d.txt"), result.output());
    }

    @Test
    void lsWithNamesPrintsOnlyThoseFiles() throws DomainException {
        when(versionControl.branchStatus()).thenReturn(List.of(new FileStatus("d.txt", FileState.REMOVED)));
        when(files.listFiles(List.of("a.txt", "c.txt"))).thenReturn(List.of(committed("a.txt"), added("c.txt")));

        CommandOutcome result = run("ls a.txt c.txt");

        assertTrue(result.success());
        assertEquals(List.of("  a.txt", "+ c.txt"), result.output());
        verify(files, never()).listFiles();
    }

    @Test
    void lsWithNamesPrintsARequestedRemovalWithItsMark() throws DomainException {
        when(versionControl.branchStatus()).thenReturn(List.of(
                new FileStatus("d.txt", FileState.REMOVED),
                new FileStatus("e.txt", FileState.REMOVED)));
        when(files.listFiles(List.of("a.txt"))).thenReturn(List.of(committed("a.txt")));

        CommandOutcome result = run("ls a.txt d.txt");

        assertEquals(List.of("  a.txt", "- d.txt"), result.output());
    }

    @Test
    void lsWithOnlyRemovedNamesDoesNotListTheOtherFiles() throws DomainException {
        when(versionControl.branchStatus()).thenReturn(List.of(new FileStatus("d.txt", FileState.REMOVED)));

        CommandOutcome result = run("ls d.txt");

        assertEquals(List.of("- d.txt"), result.output());
        verify(files, never()).listFiles();
        verify(files, never()).listFiles(anyList());
    }

    @Test
    void lsLongWithNamesAddsTheDetailsOfThoseFiles() throws DomainException {
        when(versionControl.branchStatus()).thenReturn(List.of());
        when(files.listFiles(List.of("b.txt"))).thenReturn(List.of(modified("b.txt")));
        String date = BuiltInCommands.COMMIT_DATE_FORMAT.format(COMMIT);

        CommandOutcome result = run("ls -l b.txt");

        assertEquals(List.of("  b.txt*  " + date), result.output());
    }

    @Test
    void lsWithAnUnknownFileShowsTheErrorOfTheDomain() throws DomainException {
        when(versionControl.branchStatus()).thenReturn(List.of());
        when(files.listFiles(List.of("x.txt"))).thenThrow(new DomainException("error.file.unknown", "x.txt"));

        CommandOutcome result = run("ls x.txt");

        assertFalse(result.success());
        assertEquals("error.file.unknown", result.messageKey());
        assertEquals(List.of("x.txt"), result.parameters());
    }

    @Test
    void lsKeepsTheDomainError() throws DomainException {
        when(files.listFiles()).thenThrow(new DomainException("error.repository.none"));

        CommandOutcome result = run("ls");

        assertFalse(result.success());
        assertEquals("error.repository.none", result.messageKey());
    }
}
