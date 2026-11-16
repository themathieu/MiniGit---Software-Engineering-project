package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.*;
import ch.supsi.minigit.frontend.model.operation.FileOperations;
import ch.supsi.minigit.frontend.model.operation.VersionControlOperations;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuiltInCommandsTest {

    // the handlers only forward to the operations: a mock is enough, and needs no backend
    private final VersionControlOperations versionControl = mock(VersionControlOperations.class);
    private final FileOperations files = mock(FileOperations.class);
    private final CommandInterpreter interpreter = BuiltInCommands.interpreter(files, versionControl);

    @Test
    void registerBranchClearCommitHelpRmAndTouch() {
        CommandRegistry registry = new CommandRegistry();

        BuiltInCommands.registerAll(registry, files, versionControl);

        assertEquals(List.of("branch", "clear", "commit", "help", "rm", "touch"),
                registry.contracts().stream().map(CommandContract::name).toList());
    }

    @Test
    void clearAsksToClearTheOutputArea() {
        CommandResult result = interpreter.interpret("clear").orElseThrow();

        assertTrue(result.outcome().success());
        assertTrue(result.clearOutput());
        verifyNoInteractions(files);
    }

    @Test
    void helpListsTheSynopsisOfTheBuiltInCommands() {
        CommandResult result = interpreter.interpret("help").orElseThrow();

        assertEquals(List.of("branch -l | -s", "clear", "commit -m \"message\" FILE...", "help", "rm FILE...", "touch FILE..."), result.output());
        verifyNoInteractions(files);
    }

    // the point is that the typed arguments reach the operations unchanged, in order
    @Test
    void touchPassesTheArgumentsToTheFileOperations() {
        OperationOutcome expected = OperationOutcome.success("files.created", "a.txt", "b.txt");
        when(files.addFiles(List.of("a.txt", "b.txt"))).thenReturn(expected);

        CommandResult result = interpreter.interpret("touch a.txt b.txt").orElseThrow();

        assertSame(expected, result.outcome());
        assertFalse(result.hasOutput());
    }

    @Test
    void rmPassesTheArgumentsToTheFileOperations() {
        OperationOutcome expected = OperationOutcome.success("files.removed", "a.txt", "b.txt");
        when(files.removeFiles(List.of("a.txt", "b.txt"))).thenReturn(expected);

        CommandResult result = interpreter.interpret("rm a.txt b.txt").orElseThrow();

        assertSame(expected, result.outcome());
        assertFalse(result.hasOutput());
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
    void commitPassesTheMessageAndTheFilesToTheVersionControlOperations() {
        OperationOutcome expected = OperationOutcome.success("files.committed", "a.txt", "b.txt");
        when(versionControl.commit("first version", List.of("a.txt", "b.txt"))).thenReturn(expected);

        CommandResult result = interpreter.interpret("commit -m \"first version\" a.txt b.txt").orElseThrow();

        assertSame(expected, result.outcome());
        assertFalse(result.hasOutput());
        verifyNoInteractions(files);
    }

    @Test
    void commitLetsTheBackendRejectAnEmptyMessage() {
        interpreter.interpret("commit -m \"\" a.txt");

        verify(versionControl).commit("", List.of("a.txt"));
    }

    @Test
    void commitWithWrongSyntaxShowsTheUsageAndCommitsNothing() {
        for (String line : new String[]{"commit a.txt", "commit -m \"msg\"", "commit -m", "commit -x \"msg\" a.txt"}) {
            CommandResult result = interpreter.interpret(line).orElseThrow();

            assertEquals(CommandParser.USAGE_KEY, result.outcome().messageKey());
            assertEquals(List.of("commit -m \"message\" FILE..."), result.outcome().parameters());
        }
        verifyNoInteractions(versionControl);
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
    void rejectsANullRegistryOrOperations() {
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(null, files, versionControl));
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(new CommandRegistry(), null, versionControl));
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(new CommandRegistry(), files, null));
    }

    @Test
    void branchContractTakesOptionsLAndSAndNoArguments() {
        CommandContract contract = BuiltInCommandsContracts.BRANCH_CONTRACT;

        assertEquals("branch", contract.name());
        assertEquals(List.of(OptionSpec.flag("-l"), OptionSpec.flag("-s")), contract.options());
        assertEquals(0, contract.minArgs());
        assertEquals(0, contract.maxArgs());
        assertEquals("branch -l | -s", contract.synopsis());
    }

    @Test
    void branchPrintsThePendingFilesOnePerLine() {
        BranchStatusResult expected = BranchStatusResult.of(List.of(
                new PendingFile("a.txt", PendingChange.NEW),
                new PendingFile("b.txt", PendingChange.MODIFIED)));
        when(versionControl.branchStatus()).thenReturn(expected);

        CommandResult result = interpreter.interpret("branch -s").orElseThrow();

        assertTrue(result.outcome().success());
        assertEquals(List.of("a.txt", "b.txt"), result.output());
        assertFalse(result.clearOutput());
        verify(versionControl).branchStatus();
        verifyNoInteractions(files);
    }

    @Test
    void branchWithNothingPendingProducesAnEmptyOutput() {
        when(versionControl.branchStatus()).thenReturn(BranchStatusResult.of(List.of()));

        CommandResult result = interpreter.interpret("branch -s").orElseThrow();

        assertTrue(result.outcome().success());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchTranslatesADomainError() {
        when(versionControl.branchStatus()).thenReturn(
                BranchStatusResult.error(OperationOutcome.error("error.repository.none")));

        CommandResult result = interpreter.interpret("branch -s").orElseThrow();

        assertFalse(result.outcome().success());
        assertEquals("error.repository.none", result.outcome().messageKey());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchWithoutOptionsShowsTheUsage() {
        CommandResult result = interpreter.interpret("branch").orElseThrow();

        assertEquals(CommandParser.USAGE_KEY, result.outcome().messageKey());
        assertEquals(List.of("branch -l | -s"), result.outcome().parameters());
        verifyNoInteractions(versionControl);
    }

    @Test
    void branchWithWrongSyntaxShowsTheUsage() {
        for (String line : new String[]{"branch", "branch -s extra", "branch -l extra", "branch -l -s",
                "branch -s -l", "branch -l -l", "branch -x", "branch foo"}) {
            CommandResult result = interpreter.interpret(line).orElseThrow();

            assertEquals(CommandParser.USAGE_KEY, result.outcome().messageKey(), line);
            assertEquals(List.of("branch -l | -s"), result.outcome().parameters(), line);
        }
        verifyNoInteractions(versionControl);
    }

    @Test
    void branchListPrintsTheBranchesOnePerLineMarkingTheCurrentOne() {
        when(versionControl.listBranches()).thenReturn(BranchListResult.of(List.of("main", "dev", "feature"), "dev"));

        CommandResult result = interpreter.interpret("branch -l").orElseThrow();

        assertTrue(result.outcome().success());
        assertEquals(List.of("  main", "* dev", "  feature"), result.output());
        assertFalse(result.clearOutput());
        verify(versionControl).listBranches();
        verify(versionControl, never()).branchStatus();
        verifyNoInteractions(files);
    }

    @Test
    void branchListTranslatesADomainError() {
        when(versionControl.listBranches()).thenReturn(
                BranchListResult.error(OperationOutcome.error("error.repository.none")));

        CommandResult result = interpreter.interpret("branch -l").orElseThrow();

        assertFalse(result.outcome().success());
        assertEquals("error.repository.none", result.outcome().messageKey());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchStatusDoesNotListTheBranches() {
        when(versionControl.branchStatus()).thenReturn(BranchStatusResult.of(List.of()));

        interpreter.interpret("branch -s");

        verify(versionControl).branchStatus();
        verify(versionControl, never()).listBranches();
    }
}
