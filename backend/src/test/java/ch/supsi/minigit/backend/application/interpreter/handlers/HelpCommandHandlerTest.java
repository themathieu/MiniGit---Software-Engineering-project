package ch.supsi.minigit.backend.application.interpreter.handlers;

import ch.supsi.minigit.backend.application.interpreter.CommandRegistry;
import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.interpreter.ValidatedCommand;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static ch.supsi.minigit.backend.application.interpreter.BuiltInCommandsContracts.*;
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
        registry.register(TOUCH_CONTRACT, cmd -> CommandResult.success(List.of()));
        registry.register(HELP_CONTRACT, help);
        registry.register(CLEAR_CONTRACT, cmd -> CommandResult.success(List.of()));

        CommandResult result = help.handle(HELP);

        assertTrue(result.outcome().success());
        assertEquals(List.of("clear", "help", "touch FILE..."), result.output());
    }

    @Test
    void includesTheCommandsRegisteredAfterTheHandlerWasCreated() {
        CommandRegistry registry = new CommandRegistry();
        HelpCommandHandler help = new HelpCommandHandler(registry);
        registry.register(HELP_CONTRACT, help);

        assertEquals(List.of("help"), help.handle(HELP).output());

        registry.register(TOUCH_CONTRACT, cmd -> CommandResult.success(List.of()));

        assertEquals(List.of("help", "touch FILE..."), help.handle(HELP).output());
    }

    @Test
    void rejectsANullRegistry() {
        assertThrows(NullPointerException.class, () -> new HelpCommandHandler(null));
    }
}