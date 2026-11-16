package ch.supsi.minigit.backend.application.interpreter;

import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CommandExecutorTest {

    private static final CommandContract INIT_CONTRACT = CommandContract.builder("init")
            .arguments(1, 1)
            .synopsis("init NAME")
            .build();

    private CommandRegistry registryWith(CommandContract contract, CommandHandler handler) {
        CommandRegistry registry = new CommandRegistry();
        registry.register(contract, handler);
        return registry;
    }

    @Test
    void executeDelegatesTheValidatedCommandToTheRegisteredHandler() {
        CommandHandler fakeHandler = cmd ->
                CommandResult.of(OperationOutcome.success("repository.created", cmd.arguments().getFirst()));

        CommandExecutor executor = new CommandExecutor(registryWith(INIT_CONTRACT, fakeHandler));
        ValidatedCommand command = new ValidatedCommand(INIT_CONTRACT, Map.of(), List.of("my-repo"));

        CommandResult result = executor.execute(command);

        assertTrue(result.outcome().success());
        assertEquals("repository.created", result.outcome().messageKey());
        assertEquals(List.of("my-repo"), result.outcome().parameters());
    }

    @Test
    void executeReturnsTheOutputOfTheHandler() {
        CommandHandler fakeHandler = cmd -> CommandResult.success(List.of("line 1", "line 2"));

        CommandExecutor executor = new CommandExecutor(registryWith(INIT_CONTRACT, fakeHandler));
        ValidatedCommand command = new ValidatedCommand(INIT_CONTRACT, Map.of(), List.of("my-repo"));

        assertEquals(List.of("line 1", "line 2"), executor.execute(command).output());
    }

    @Test
    void executeReturnsErrorOutcomeWhenHandlerThrowsRuntimeException() {
        CommandHandler failingHandler = cmd -> {
            throw new RuntimeException("disk full");
        };

        CommandExecutor executor = new CommandExecutor(registryWith(INIT_CONTRACT, failingHandler));
        ValidatedCommand command = new ValidatedCommand(INIT_CONTRACT, Map.of(), List.of("my-repo"));

        CommandResult result = executor.execute(command);

        assertTrue(result.outcome().isError());
        assertEquals(CommandExecutor.RUNTIME_ERROR_KEY, result.outcome().messageKey());
        assertTrue(result.outcome().parameters().contains("disk full"));
        assertFalse(result.hasOutput());
    }

    @Test
    void executeThrowsWhenNoHandlerIsRegistered() {
        CommandExecutor executor = new CommandExecutor(new CommandRegistry());
        ValidatedCommand command = new ValidatedCommand(INIT_CONTRACT, Map.of(), List.of("my-repo"));

        assertThrows(IllegalArgumentException.class, () -> executor.execute(command));
    }
}