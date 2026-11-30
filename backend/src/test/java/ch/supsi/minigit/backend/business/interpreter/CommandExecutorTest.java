package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CommandExecutorTest {

    private static final CommandContract INIT_CONTRACT = CommandContract.builder("init")
            .arguments(1, 1)
            .synopsis("init NAME")
            .build();

    private static final ValidatedCommand INIT = new ValidatedCommand(INIT_CONTRACT, Map.of(), List.of("my-repo"));

    private CommandExecutor executorOf(CommandHandler handler) {
        CommandRegistry registry = new CommandRegistry();
        registry.register(INIT_CONTRACT, handler);
        return new CommandExecutor(registry);
    }

    @Test
    void executeDelegatesTheValidatedCommandToTheRegisteredHandler() {
        CommandExecutor executor = executorOf(cmd -> {
            assertEquals(List.of("my-repo"), cmd.arguments());
            return CommandOutcome.modification();
        });

        CommandOutcome result = executor.execute(INIT);

        assertTrue(result.success());
        assertTrue(result.stateChanged());
    }

    @Test
    void executeReturnsTheOutputOfTheHandler() {
        CommandExecutor executor = executorOf(cmd -> CommandOutcome.success(List.of("line 1", "line 2")));

        assertEquals(List.of("line 1", "line 2"), executor.execute(INIT).output());
    }

    @Test
    void executeTurnsADomainErrorOfTheHandlerIntoAnErrorOutcomeWithTheSameKeyAndParameters() {
        CommandExecutor executor = executorOf(cmd -> {
            throw new DomainException("error.file.duplicate", "a.txt");
        });

        CommandOutcome result = executor.execute(INIT);

        assertFalse(result.success());
        assertFalse(result.stateChanged());
        assertEquals("error.file.duplicate", result.messageKey());
        assertEquals(List.of("a.txt"), result.parameters());
        assertFalse(result.hasOutput());
    }

    @Test
    void executeReturnsErrorOutcomeWhenHandlerThrowsRuntimeException() {
        CommandExecutor executor = executorOf(cmd -> {
            throw new RuntimeException("disk full");
        });

        CommandOutcome result = executor.execute(INIT);

        assertFalse(result.success());
        assertEquals(CommandExecutor.RUNTIME_ERROR_KEY, result.messageKey());
        assertTrue(result.parameters().contains("disk full"));
        assertFalse(result.hasOutput());
    }

    @Test
    void executeThrowsWhenNoHandlerIsRegistered() {
        CommandExecutor executor = new CommandExecutor(new CommandRegistry());

        assertThrows(IllegalArgumentException.class, () -> executor.execute(INIT));
    }
}
