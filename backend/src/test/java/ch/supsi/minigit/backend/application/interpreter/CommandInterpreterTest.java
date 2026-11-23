package ch.supsi.minigit.backend.application.interpreter;

import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.OperationOutcome;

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
            return CommandResult.of(OperationOutcome.success("files.created", cmd.arguments().toArray()));
        });
        return new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry));
    }

    @Test
    void aValidCommandIsExecutedByItsHandler() {
        CommandResult result = newInterpreter().execute("touch \"a.txt\" b.txt").orElseThrow();

        assertTrue(result.outcome().success());
        assertEquals("files.created", result.outcome().messageKey());
        assertEquals(List.of(List.of("a.txt", "b.txt")), touched);
    }

    @Test
    void anUnknownCommandGivesANotFoundError() {
        OperationOutcome outcome = newInterpreter().execute("foo a.txt").orElseThrow().outcome();

        assertTrue(outcome.isError());
        assertEquals(CommandParser.COMMAND_NOT_FOUND_KEY, outcome.messageKey());
        assertEquals(List.of("foo"), outcome.parameters());
        assertEquals(List.of(), touched);
    }

    @Test
    void aWrongSyntaxGivesTheUsageAndRunsNothing() {
        OperationOutcome outcome = newInterpreter().execute("touch").orElseThrow().outcome();

        assertTrue(outcome.isError());
        assertEquals(CommandParser.USAGE_KEY, outcome.messageKey());
        assertEquals(List.of(BuiltInCommandsContracts.TOUCH_CONTRACT.synopsis()), outcome.parameters());
        assertEquals(List.of(), touched);
    }

    @Test
    void anUnclosedQuoteGivesAnErrorAndRunsNothing() {
        OperationOutcome outcome = newInterpreter().execute("touch \"a.txt").orElseThrow().outcome();

        assertTrue(outcome.isError());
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