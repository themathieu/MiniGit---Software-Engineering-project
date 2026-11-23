package ch.supsi.minigit.backend.application.interpreter;

import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static ch.supsi.minigit.backend.application.interpreter.CommandContract.UNLIMITED;
import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {

    private static final CommandContract CLEAR = CommandContract.builder("clear")
            .synopsis("clear")
            .build();
    private static final CommandContract TOUCH = CommandContract.builder("touch")
            .arguments(1, UNLIMITED)
            .synopsis("touch FILE...")
            .build();
    private static final CommandContract LS = CommandContract.builder("ls")
            .option(OptionSpec.flag("-l"))
            .arguments(0, UNLIMITED)
            .synopsis("ls [-l] FILE...")
            .build();
    private static final CommandContract COMMIT = CommandContract.builder("commit")
            .option(OptionSpec.requiredWithValue("-m"))
            .arguments(1, UNLIMITED)
            .synopsis("commit -m \"message\" FILE...")
            .build();
    private static final CommandContract CHECKOUT = CommandContract.builder("checkout")
            .option(OptionSpec.flag("-b"))
            .arguments(1, 1)
            .synopsis("checkout [-b] BRANCH")
            .build();

    private static CommandParser newParser() {
        CommandRegistry registry = new CommandRegistry();
        for (CommandContract contract : List.of(CLEAR, TOUCH, LS, COMMIT, CHECKOUT)) {
            registry.register(contract, cmd -> CommandResult.of(OperationOutcome.success(CommandResult.SUCCESS_KEY)));
        }
        return new CommandParser(registry);
    }

    private static ValidatedCommand parse(String line) throws InterpreterException {
        return newParser().parse(Tokenizer.tokenize(line));
    }

    private static void assertUsage(String line, CommandContract contract) {
        InterpreterException e = assertThrows(InterpreterException.class, () -> parse(line), line);

        assertEquals(CommandParser.USAGE_KEY, e.getMessageKey(), line);
        assertEquals(List.of(contract.synopsis()), e.getParameters(), line);
    }

    @Test
    void anUnknownCommandIsNotFound() {
        for (String line : new String[]{"foo a.txt", "foo", "Touch a.txt", "\"\""}) {
            String name = assertDoesNotThrow(() -> Tokenizer.tokenize(line)).getFirst().text();

            InterpreterException e = assertThrows(InterpreterException.class, () -> parse(line), line);

            assertEquals(CommandParser.COMMAND_NOT_FOUND_KEY, e.getMessageKey(), line);
            assertEquals(List.of(name), e.getParameters(), line);
        }
    }

    @Test
    void aCommandWithoutOptionsAndArgumentsIsValid() throws InterpreterException {
        ValidatedCommand command = parse("clear");

        assertSame(CLEAR, command.contract());
        assertEquals(Map.of(), command.options());
        assertEquals(List.of(), command.arguments());
    }

    @Test
    void argumentsAreCollectedInOrder() throws InterpreterException {
        assertEquals(List.of("b.txt", "a.txt"), parse("touch b.txt a.txt").arguments());
    }

    @Test
    void aWrongNumberOfArgumentsGivesTheUsage() {
        assertUsage("clear now", CLEAR);
        assertUsage("touch", TOUCH);
        assertUsage("checkout", CHECKOUT);
        assertUsage("checkout dev main", CHECKOUT);
    }

    @Test
    void aFlagIsRecordedWithoutAValue() throws InterpreterException {
        ValidatedCommand command = parse("ls -l a.txt");

        assertTrue(command.hasOption("-l"));
        assertEquals(CommandParser.FLAG_VALUE, command.optionValue("-l"));
        assertEquals(List.of("a.txt"), command.arguments());
    }

    @Test
    void anOptionalFlagCanBeLeftOut() throws InterpreterException {
        ValidatedCommand command = parse("checkout dev");

        assertFalse(command.hasOption("-b"));
        assertEquals(List.of("dev"), command.arguments());
    }

    @Test
    void anUndeclaredOptionGivesTheUsage() {
        assertUsage("ls -x", LS);
        assertUsage("touch -l a.txt", TOUCH);
    }

    @Test
    void anOptionWithAValueTakesTheNextToken() throws InterpreterException {
        ValidatedCommand command = parse("commit -m \"fix login\" a.txt b.txt");

        assertEquals("fix login", command.optionValue("-m"));
        assertEquals(List.of("a.txt", "b.txt"), command.arguments());
    }

    @Test
    void theValueOfAnOptionMayLookLikeAnOption() throws InterpreterException {
        assertEquals("-wip", parse("commit -m -wip a.txt").optionValue("-m"));
    }

    @Test
    void anEmptyQuotedValueIsKept() throws InterpreterException {
        assertEquals("", parse("commit -m \"\" a.txt").optionValue("-m"));
    }

    @Test
    void aMissingValueGivesTheUsage() {
        assertUsage("commit -m", COMMIT);
        assertUsage("commit a.txt -m", COMMIT);
    }

    @Test
    void aMissingRequiredOptionGivesTheUsage() {
        assertUsage("commit a.txt", COMMIT);
    }

    @Test
    void aRepeatedOptionGivesTheUsage() {
        assertUsage("commit -m x -m y a.txt", COMMIT);
        assertUsage("ls -l -l", LS);
    }

    @Test
    void optionsMayAppearAfterTheArguments() throws InterpreterException {
        ValidatedCommand command = parse("commit a.txt -m fix b.txt");

        assertEquals("fix", command.optionValue("-m"));
        assertEquals(List.of("a.txt", "b.txt"), command.arguments());
    }

    @Test
    void aQuotedTokenIsNeverAnOption() throws InterpreterException {
        assertEquals(List.of("-l"), parse("touch \"-l\"").arguments());

        ValidatedCommand command = parse("ls \"-l\"");
        assertFalse(command.hasOption("-l"));
        assertEquals(List.of("-l"), command.arguments());
    }

    @Test
    void aLoneDashIsAnArgument() throws InterpreterException {
        assertEquals(List.of("-"), parse("touch -").arguments());
    }

    @Test
    void anEmptyTokenListIsAProgrammingError() {
        CommandParser parser = newParser();

        assertThrows(IllegalArgumentException.class, () -> parser.parse(List.of()));
        assertThrows(NullPointerException.class, () -> parser.parse(null));
    }

    @Test
    void theRegistryIsRequired() {
        assertThrows(NullPointerException.class, () -> new CommandParser(null));
    }
}