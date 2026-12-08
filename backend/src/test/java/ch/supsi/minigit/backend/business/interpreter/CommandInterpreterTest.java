package ch.supsi.minigit.backend.business.interpreter;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandInterpreterTest {

    private final List<List<String>> touched = new ArrayList<>();

    private CommandInterpreter newInterpreter() {
        CommandRegistry registry = new CommandRegistry();
        registry.register(BuiltInCommandsContracts.TOUCH_CONTRACT, cmd -> {
            touched.add(cmd.arguments());
            return CommandOutcome.modification();
        });
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }

    @Test
    void aValidCommandIsExecutedByItsHandler() {
        CommandOutcome result = newInterpreter().execute("touch \"a.txt\" b.txt").orElseThrow();

        assertTrue(result.success());
        assertEquals(CommandOutcome.SUCCESS_KEY, result.messageKey());
        assertEquals(List.of(List.of("a.txt", "b.txt")), touched);
    }

    @Test
    void anUnknownCommandGivesANotFoundError() {
        CommandOutcome outcome = newInterpreter().execute("foo a.txt").orElseThrow();

        assertFalse(outcome.success());
        assertEquals(CommandParser.COMMAND_NOT_FOUND_KEY, outcome.messageKey());
        assertEquals(List.of("foo"), outcome.parameters());
        assertEquals(List.of(), touched);
    }

    @Test
    void aWrongSyntaxGivesTheUsageAndRunsNothing() {
        CommandOutcome outcome = newInterpreter().execute("touch").orElseThrow();

        assertFalse(outcome.success());
        assertEquals(CommandParser.USAGE_KEY, outcome.messageKey());
        assertEquals(List.of(BuiltInCommandsContracts.TOUCH_CONTRACT.synopsis()), outcome.parameters());
        assertEquals(List.of(), touched);
    }

    @Test
    void anUnclosedQuoteGivesAnErrorAndRunsNothing() {
        CommandOutcome outcome = newInterpreter().execute("touch \"a.txt").orElseThrow();

        assertFalse(outcome.success());
        assertEquals(Tokenizer.UNCLOSED_QUOTE_KEY, outcome.messageKey());
        assertEquals(List.of(), outcome.parameters());
        assertEquals(List.of(), touched);
    }

    @Test
    void aBlankLineHoldsNoCommand() {
        CommandInterpreter interpreter = newInterpreter();

        for (String blank : new String[]{"", "   ", "\t"}) {
            assertTrue(interpreter.execute(blank).isEmpty(), "input: [" + blank + "]");
        }
        assertEquals(List.of(), touched);
    }

    @Test
    void parserAndExecutorAreRequired() {
        CommandRegistry registry = new CommandRegistry();

        assertThrows(NullPointerException.class, () -> new CommandInterpreter(null, new CommandExecutor(registry)));
        assertThrows(NullPointerException.class, () -> new CommandInterpreter(new CommandParser(registry), null));
    }
}