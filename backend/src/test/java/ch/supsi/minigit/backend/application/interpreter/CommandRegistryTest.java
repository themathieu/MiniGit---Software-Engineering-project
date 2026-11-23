package ch.supsi.minigit.backend.application.interpreter;

import ch.supsi.minigit.backend.application.CommandResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandRegistryTest {

    private static final CommandHandler NO_OP = cmd -> CommandResult.success(List.of());

    private static CommandContract contract(String name) {
        return CommandContract.builder(name).synopsis(name).build();
    }

    @Test
    void aRegisteredCommandHasItsContractAndItsHandler() {
        CommandRegistry registry = new CommandRegistry();
        CommandContract clear = contract("clear");

        registry.register(clear, NO_OP);

        assertSame(clear, registry.contract("clear").orElseThrow());
        assertSame(NO_OP, registry.handler("clear").orElseThrow());
    }

    @Test
    void anUnknownCommandHasNoContractAndNoHandler() {
        CommandRegistry registry = new CommandRegistry();

        assertTrue(registry.contract("unknown").isEmpty());
        assertTrue(registry.handler("unknown").isEmpty());
    }

    @Test
    void contractsAreSortedByName() {
        CommandRegistry registry = new CommandRegistry();
        registry.register(contract("touch"), NO_OP);
        registry.register(contract("clear"), NO_OP);
        registry.register(contract("help"), NO_OP);

        assertEquals(List.of("clear", "help", "touch"),
                registry.contracts().stream().map(CommandContract::name).toList());
    }

    @Test
    void rejectsACommandRegisteredTwice() {
        CommandRegistry registry = new CommandRegistry();
        registry.register(contract("clear"), NO_OP);

        assertThrows(IllegalArgumentException.class, () -> registry.register(contract("clear"), NO_OP));
    }

    @Test
    void rejectsNullContractOrHandler() {
        CommandRegistry registry = new CommandRegistry();

        assertThrows(NullPointerException.class, () -> registry.register(null, NO_OP));
        assertThrows(NullPointerException.class, () -> registry.register(contract("clear"), null));
    }
}