package ch.supsi.minigit.frontend.interpreter;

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

    private CommandRegistry registryWith(String name, CommandHandler handler) {
        CommandRegistry registry = new CommandRegistry();
        registry.register(name, handler);
        return registry;
    }

    @Test
    void executeDelegatesTheValidatedCommandToTheRegisteredHandler() {
        CommandHandler fakeHandler = cmd ->
                OperationOutcome.success("repository.created", cmd.arguments().getFirst());

        CommandExecutor executor = new CommandExecutor(registryWith("init", fakeHandler));
        ValidatedCommand command = new ValidatedCommand(INIT_CONTRACT, Map.of(), List.of("my-repo"));

        OperationOutcome outcome = executor.execute(command);

        assertTrue(outcome.success());
        assertEquals("repository.created", outcome.messageKey());
        assertEquals(List.of("my-repo"), outcome.parameters());
    }

    @Test
    void executeReturnsErrorOutcomeWhenHandlerThrowsRuntimeException() {
        CommandHandler failingHandler = cmd -> {
            throw new RuntimeException("disk full");
        };

        CommandExecutor executor = new CommandExecutor(registryWith("init", failingHandler));
        ValidatedCommand command = new ValidatedCommand(INIT_CONTRACT, Map.of(), List.of("my-repo"));

        OperationOutcome outcome = executor.execute(command);

        assertTrue(outcome.isError());
        assertEquals(CommandExecutor.RUNTIME_ERROR_KEY, outcome.messageKey());
        assertTrue(outcome.parameters().contains("disk full"));
    }

    @Test
    void executeThrowsWhenNoHandlerIsRegistered() {
        CommandExecutor executor = new CommandExecutor(new CommandRegistry());
        ValidatedCommand command = new ValidatedCommand(INIT_CONTRACT, Map.of(), List.of("my-repo"));

        assertThrows(IllegalArgumentException.class, () -> executor.execute(command));
    }
}