package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuiltInCommandsTest {

    private static MiniGitApplication newBackend() {
        return new MiniGitApplicationImpl(new DefaultRepositoryService());
    }

    @Test
    void clearAsksToClearTheOutputArea() {
        CommandInterpreter interpreter = BuiltInCommands.interpreter(newBackend());

        CommandResult result = interpreter.interpret("clear").orElseThrow();

        assertTrue(result.outcome().success());
        assertTrue(result.clearOutput());
    }

    @Test
    void helpListsTheSynopsisOfTheBuiltInCommands() {
        CommandInterpreter interpreter = BuiltInCommands.interpreter(newBackend());

        CommandResult result = interpreter.interpret("help").orElseThrow();

        assertEquals(List.of("clear", "help", "rm FILE...", "touch FILE..."), result.output());
    }

    @Test
    void touchPassesTheArgumentsToTheBackend() {
        OperationOutcome expected = OperationOutcome.success("files.created", "a.txt, b.txt");
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.addFiles(List.of("a.txt", "b.txt"))).thenReturn(expected);
        CommandInterpreter interpreter = BuiltInCommands.interpreter(backend);

        CommandResult result = interpreter.interpret("touch a.txt b.txt").orElseThrow();

        assertSame(expected, result.outcome());
        verify(backend).addFiles(List.of("a.txt", "b.txt"));
    }

    @Test
    void rejectsANullRegistryOrBackend() {
        MiniGitApplication backend = newBackend();

        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(null, backend));
        assertThrows(NullPointerException.class, () -> BuiltInCommands.registerAll(new CommandRegistry(), null));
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
    void registersClearHelpRmAndTouch() {
        CommandRegistry registry = new CommandRegistry();

        BuiltInCommands.registerAll(registry, newBackend());

        assertEquals(List.of("clear", "help", "rm", "touch"),
                registry.contracts().stream().map(CommandContract::name).toList());
    }

    // mock: the point is that the typed arguments reach the backend unchanged, in order
    @Test
    void rmPassesTheArgumentsToTheBackend() {
        OperationOutcome expected = OperationOutcome.success("files.removed", "a.txt", "b.txt");
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.removeFiles(List.of("a.txt", "b.txt"))).thenReturn(expected);
        CommandInterpreter interpreter = BuiltInCommands.interpreter(backend);

        CommandResult result = interpreter.interpret("rm a.txt b.txt").orElseThrow();

        assertSame(expected, result.outcome());
        assertFalse(result.hasOutput());
    }
}