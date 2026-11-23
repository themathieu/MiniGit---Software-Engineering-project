package ch.supsi.minigit.backend.application.interpreter;

import ch.supsi.minigit.backend.application.BranchListResult;
import ch.supsi.minigit.backend.application.BranchStatusResult;
import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuiltInCommandsTest {

    // the handlers only forward to the application: a mock is enough, and needs no real repository
    private final MiniGitApplication application = mock(MiniGitApplication.class);
    private final CommandInterpreter interpreter = BuiltInCommands.interpreter(application);

    @Test
    void registerBranchCheckoutClearCommitHelpRmAndTouch() {
        CommandRegistry registry = new CommandRegistry();

        BuiltInCommands.registerAll(registry, application);

        assertEquals(List.of("branch", "checkout", "clear", "commit", "help", "merge", "rm", "touch"),
                registry.contracts().stream().map(CommandContract::name).toList());
    }

    @Test
    void clearAsksToClearTheOutputArea() {
        CommandResult result = interpreter.execute("clear").orElseThrow();

        assertTrue(result.outcome().success());
        assertTrue(result.clearOutput());
        verifyNoInteractions(application);
    }

    @Test
    void helpListsTheSynopsisOfTheBuiltInCommands() {
        CommandResult result = interpreter.execute("help").orElseThrow();

        assertEquals(List.of("branch -l | -s | -d BRANCH", "checkout [-b] BRANCH", "clear", "commit -m \"message\" FILE...", "help", "merge BRANCH", "rm FILE...", "touch FILE..."), result.output());
        verifyNoInteractions(application);
    }

    // the point is that the typed arguments reach the operations unchanged, in order
    @Test
    void touchPassesTheArgumentsToTheApplication() {
        OperationOutcome expected = OperationOutcome.success("files.created", "a.txt", "b.txt");
        when(application.addFiles(List.of("a.txt", "b.txt"))).thenReturn(expected);

        CommandResult result = interpreter.execute("touch a.txt b.txt").orElseThrow();

        assertSame(expected, result.outcome());
        assertFalse(result.hasOutput());
    }

    @Test
    void rmPassesTheArgumentsToTheApplication() {
        OperationOutcome expected = OperationOutcome.success("files.removed", "a.txt", "b.txt");
        when(application.removeFiles(List.of("a.txt", "b.txt"))).thenReturn(expected);

        CommandResult result = interpreter.execute("rm a.txt b.txt").orElseThrow();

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
    void commitPassesTheMessageAndTheFilesToTheApplication() {
        OperationOutcome expected = OperationOutcome.success("files.committed", "a.txt", "b.txt");
        when(application.commit("first version", List.of("a.txt", "b.txt"))).thenReturn(expected);

        CommandResult result = interpreter.execute("commit -m \"first version\" a.txt b.txt").orElseThrow();

        assertSame(expected, result.outcome());
        assertFalse(result.hasOutput());
    }

    @Test
    void commitLetsTheBackendRejectAnEmptyMessage() {
        interpreter.execute("commit -m \"\" a.txt");

        verify(application).commit("", List.of("a.txt"));
    }

    @Test
    void commitWithWrongSyntaxShowsTheUsageAndCommitsNothing() {
        for (String line : new String[]{"commit a.txt", "commit -m \"msg\"", "commit -m", "commit -x \"msg\" a.txt"}) {
            CommandResult result = interpreter.execute(line).orElseThrow();

            assertEquals(CommandParser.USAGE_KEY, result.outcome().messageKey());
            assertEquals(List.of("commit -m \"message\" FILE..."), result.outcome().parameters());
        }
        verifyNoInteractions(application);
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
    void rejectsANullRegistryOrApplication() {
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(null, application));
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(new CommandRegistry(), null));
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
    void branchPrintsThePendingFilesOnePerLine() {
        BranchStatusResult expected = BranchStatusResult.of(List.of(
                new PendingFile("a.txt", PendingChange.NEW),
                new PendingFile("b.txt", PendingChange.MODIFIED)));
        when(application.branchStatus()).thenReturn(expected);

        CommandResult result = interpreter.execute("branch -s").orElseThrow();

        assertTrue(result.outcome().success());
        assertEquals(List.of("a.txt", "b.txt"), result.output());
        assertFalse(result.clearOutput());
        verify(application).branchStatus();
    }

    @Test
    void branchWithNothingPendingProducesAnEmptyOutput() {
        when(application.branchStatus()).thenReturn(BranchStatusResult.of(List.of()));

        CommandResult result = interpreter.execute("branch -s").orElseThrow();

        assertTrue(result.outcome().success());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchTranslatesADomainError() {
        when(application.branchStatus()).thenReturn(
                BranchStatusResult.error(OperationOutcome.error("error.repository.none")));

        CommandResult result = interpreter.execute("branch -s").orElseThrow();

        assertFalse(result.outcome().success());
        assertEquals("error.repository.none", result.outcome().messageKey());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchWithoutOptionsShowsTheUsage() {
        CommandResult result = interpreter.execute("branch").orElseThrow();

        assertEquals(CommandParser.USAGE_KEY, result.outcome().messageKey());
        assertEquals(List.of("branch -l | -s | -d BRANCH"), result.outcome().parameters());
        verifyNoInteractions(application);
    }

    @Test
    void branchWithWrongSyntaxShowsTheUsage() {
        for (String line : new String[]{"branch", "branch -s extra", "branch -l extra", "branch -l -s",
                "branch -s -l", "branch -l -l", "branch -x", "branch foo",
                "branch -d", "branch -d dev -l", "branch -s -d dev", "branch -d dev extra"}) {
            CommandResult result = interpreter.execute(line).orElseThrow();

            assertEquals(CommandParser.USAGE_KEY, result.outcome().messageKey(), line);
            assertEquals(List.of("branch -l | -s | -d BRANCH"), result.outcome().parameters(), line);
        }
        verifyNoInteractions(application);
    }

    // the client refreshes what it shows only after a command that modified the repository

    @Test
    void touchRmAndCommitReportAChangeOfStateWhenTheyDoSucceed() {
        when(application.addFiles(List.of("a.txt"))).thenReturn(OperationOutcome.success("files.created", "a.txt"));
        when(application.removeFiles(List.of("a.txt"))).thenReturn(OperationOutcome.success("files.removed", "a.txt"));
        when(application.commit("first", List.of("a.txt"))).thenReturn(OperationOutcome.success("files.committed", "a.txt"));

        assertTrue(interpreter.execute("touch a.txt").orElseThrow().stateChanged());
        assertTrue(interpreter.execute("rm a.txt").orElseThrow().stateChanged());
        assertTrue(interpreter.execute("commit -m first a.txt").orElseThrow().stateChanged());
    }

    @Test
    void aRefusedModificationReportsNoChangeOfState() {
        OperationOutcome refused = OperationOutcome.error("error.repository.none");
        when(application.addFiles(List.of("a.txt"))).thenReturn(refused);
        when(application.removeFiles(List.of("a.txt"))).thenReturn(refused);
        when(application.commit("first", List.of("a.txt"))).thenReturn(refused);

        assertFalse(interpreter.execute("touch a.txt").orElseThrow().stateChanged());
        assertFalse(interpreter.execute("rm a.txt").orElseThrow().stateChanged());
        assertFalse(interpreter.execute("commit -m first a.txt").orElseThrow().stateChanged());
    }

    @Test
    void helpClearAndBranchReportNoChangeOfState() {
        when(application.branchStatus()).thenReturn(BranchStatusResult.of(List.of()));
        when(application.listBranches()).thenReturn(BranchListResult.of(List.of("main"), "main"));

        assertFalse(interpreter.execute("branch -l").orElseThrow().stateChanged());
        assertFalse(interpreter.execute("help").orElseThrow().stateChanged());
        assertFalse(interpreter.execute("clear").orElseThrow().stateChanged());
        assertFalse(interpreter.execute("branch -s").orElseThrow().stateChanged());
    }

    @Test
    void branchListPrintsTheBranchesOnePerLineMarkingTheCurrentOne() {
        when(application.listBranches()).thenReturn(BranchListResult.of(List.of("main", "dev", "feature"), "dev"));

        CommandResult result = interpreter.execute("branch -l").orElseThrow();

        assertTrue(result.outcome().success());
        assertEquals(List.of("  main", "* dev", "  feature"), result.output());
        verify(application).listBranches();
        verify(application, never()).branchStatus();
    }

    @Test
    void branchListTranslatesADomainError() {
        when(application.listBranches()).thenReturn(
                BranchListResult.error(OperationOutcome.error("error.repository.none")));

        CommandResult result = interpreter.execute("branch -l").orElseThrow();

        assertFalse(result.outcome().success());
        assertEquals("error.repository.none", result.outcome().messageKey());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void branchStatusDoesNotListTheBranches() {
        when(application.branchStatus()).thenReturn(BranchStatusResult.of(List.of()));

        interpreter.execute("branch -s");

        verify(application).branchStatus();
        verify(application, never()).listBranches();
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
    void checkoutWithoutBSwitchesToTheExistingBranchAndChangesTheState() {
        OperationOutcome expected = OperationOutcome.success("branch.switched", "dev");
        when(application.checkout("dev")).thenReturn(expected);

        CommandResult result = interpreter.execute("checkout dev").orElseThrow();

        assertSame(expected, result.outcome());
        assertTrue(result.stateChanged());
        verify(application).checkout("dev");
        verify(application, never()).createBranch(any());
    }

    @Test
    void checkoutWithoutBReportsNoChangeOfStateWhenItFails() {
        when(application.checkout("dev")).thenReturn(OperationOutcome.error("error.branch.unknown", "dev"));

        CommandResult result = interpreter.execute("checkout dev").orElseThrow();

        assertFalse(result.outcome().success());
        assertFalse(result.stateChanged());
    }

    @Test
    void checkoutPassesTheBranchNameToTheApplication() {
        OperationOutcome expected = OperationOutcome.success("branch.created", "dev");
        when(application.createBranch("dev")).thenReturn(expected);

        CommandResult result = interpreter.execute("checkout -b dev").orElseThrow();

        assertSame(expected, result.outcome());
        assertFalse(result.hasOutput());
        verify(application).createBranch("dev");
        verify(application, never()).checkout(any());
    }

    @Test
    void checkoutReportsAChangeOfStateWhenItSucceeds() {
        when(application.createBranch("dev")).thenReturn(OperationOutcome.success("branch.created", "dev"));

        CommandResult result = interpreter.execute("checkout -b dev").orElseThrow();

        assertTrue(result.stateChanged());
    }

    @Test
    void checkoutReportsNoChangeOfStateWhenItFails() {
        when(application.createBranch("dev")).thenReturn(OperationOutcome.error("error.branch.duplicate", "dev"));

        CommandResult result = interpreter.execute("checkout -b dev").orElseThrow();

        assertFalse(result.stateChanged());
    }

    @Test
    void checkoutWithWrongSyntaxShowsTheUsageAndCallsNothing() {
        for (String line : new String[]{"checkout", "checkout -b", "checkout dev main", "checkout -b dev extra", "checkout -x dev"}) {
            CommandResult result = interpreter.execute(line).orElseThrow();

            assertEquals(CommandParser.USAGE_KEY, result.outcome().messageKey(), line);
            assertEquals(List.of("checkout [-b] BRANCH"), result.outcome().parameters(), line);
        }
        verifyNoInteractions(application);
    }


    @Test
    void branchDeleteDeletesTheGivenBranchAndChangesTheState() {
        OperationOutcome expected = OperationOutcome.success("branch.deleted", "dev");
        when(application.deleteBranch("dev")).thenReturn(expected);

        CommandResult result = interpreter.execute("branch -d dev").orElseThrow();

        assertSame(expected, result.outcome());
        assertTrue(result.stateChanged());
        verify(application).deleteBranch("dev");
    }

    @Test
    void aRefusedDeleteChangesNothing() {
        OperationOutcome refused = OperationOutcome.error("error.branch.delete.current", "dev");
        when(application.deleteBranch("dev")).thenReturn(refused);

        CommandResult result = interpreter.execute("branch -d dev").orElseThrow();

        assertSame(refused, result.outcome());
        assertFalse(result.stateChanged());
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
    void mergePassesTheBranchNameToTheApplication() {
        OperationOutcome expected = OperationOutcome.success("branch.merged", "dev");
        when(application.merge("dev")).thenReturn(expected);

        CommandResult result = interpreter.execute("merge dev").orElseThrow();

        assertSame(expected, result.outcome());
        assertFalse(result.hasOutput());
        verify(application).merge("dev");
    }

    @Test
    void mergeReportsAChangeOfStateWhenItSucceeds() {
        when(application.merge("dev")).thenReturn(OperationOutcome.success("branch.merged", "dev"));

        CommandResult result = interpreter.execute("merge dev").orElseThrow();

        assertTrue(result.stateChanged());
    }

    @Test
    void mergeReportsNoChangeOfStateWhenItFails() {
        when(application.merge("dev")).thenReturn(OperationOutcome.error("error.branch.unknown", "dev"));

        CommandResult result = interpreter.execute("merge dev").orElseThrow();

        assertFalse(result.stateChanged());
    }

    @Test
    void mergeWithWrongSyntaxShowsTheUsageAndCallsNothing() {
        for (String line : new String[]{"merge", "merge dev main", "merge -x dev"}) {
            CommandResult result = interpreter.execute(line).orElseThrow();

            assertEquals(CommandParser.USAGE_KEY, result.outcome().messageKey(), line);
            assertEquals(List.of("merge BRANCH"), result.outcome().parameters(), line);
        }
        verifyNoInteractions(application);
    }
}
