package ch.supsi.minigit.backend.business.interpreter.handlers;

import ch.supsi.minigit.backend.business.interpreter.CommandOutcome;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistry;
import ch.supsi.minigit.backend.business.interpreter.ValidatedCommand;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static ch.supsi.minigit.backend.business.interpreter.BuiltInCommandsContracts.*;
import static org.junit.jupiter.api.Assertions.*;

class HelpCommandHandlerTest {

    private static final ValidatedCommand HELP = new ValidatedCommand(HELP_CONTRACT, Map.of(), List.of());

    @Test
    void theContractOfHelpHasNoOptionsAndNoArguments() {
        assertEquals("help", HELP_CONTRACT.name());
        assertTrue(HELP_CONTRACT.options().isEmpty());
        assertEquals(0, HELP_CONTRACT.maxArgs());
        assertEquals("help", HELP_CONTRACT.synopsis());
    }

    @Test
    void listsTheSynopsisOfEveryRegisteredCommandSortedByName() {
        CommandRegistry registry = new CommandRegistry();
        HelpCommandHandler help = new HelpCommandHandler(registry);
        registry.register(TOUCH_CONTRACT, cmd -> CommandOutcome.success(List.of()));
        registry.register(HELP_CONTRACT, help);
        registry.register(CLEAR_CONTRACT, cmd -> CommandOutcome.success(List.of()));

        CommandOutcome result = help.handle(HELP);

        assertTrue(result.success());
        assertEquals(List.of("clear", "help", "touch FILE..."), result.output());
    }

    @Test
    void includesTheCommandsRegisteredAfterTheHandlerWasCreated() {
        CommandRegistry registry = new CommandRegistry();
        HelpCommandHandler help = new HelpCommandHandler(registry);
        registry.register(HELP_CONTRACT, help);

        assertEquals(List.of("help"), help.handle(HELP).output());

        registry.register(TOUCH_CONTRACT, cmd -> CommandOutcome.success(List.of()));

        assertEquals(List.of("help", "touch FILE..."), help.handle(HELP).output());
    }

    @Test
    void rejectsANullRegistry() {
        assertThrows(NullPointerException.class, () -> new HelpCommandHandler(null));
    }
}