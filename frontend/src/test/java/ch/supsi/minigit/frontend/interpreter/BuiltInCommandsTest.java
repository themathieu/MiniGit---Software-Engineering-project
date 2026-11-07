package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;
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
    void registerClearCommitHelpRmAndTouch() {
        CommandRegistry registry = new CommandRegistry();

        BuiltInCommands.registerAll(registry, files, versionControl);

        assertEquals(List.of("clear", "commit", "help", "rm", "touch"),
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

        assertEquals(List.of("clear", "commit -m \"message\" FILE...", "help", "rm FILE...", "touch FILE..."), result.output());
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



}
