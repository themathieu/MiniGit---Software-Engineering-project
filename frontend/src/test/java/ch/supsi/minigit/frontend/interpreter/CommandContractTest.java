package ch.supsi.minigit.frontend.interpreter;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static ch.supsi.minigit.frontend.interpreter.CommandContract.UNLIMITED;
import static org.junit.jupiter.api.Assertions.*;

public class CommandContractTest {

    @Test
    void builderCreatesTheContractOfACommandWithoutOptionsAndArguments() {
        CommandContract clear = CommandContract.builder("clear").synopsis("clear").build();

        assertEquals("clear", clear.name());
        assertTrue(clear.options().isEmpty());
        assertEquals(0, clear.minArgs());
        assertEquals(0, clear.maxArgs());
        assertFalse(clear.acceptsWildcard());
        assertEquals("clear", clear.synopsis());
    }

    @Test
    void builderCreatesTheContractOfCommit() {
        CommandContract commit = CommandContract.builder("commit")
                .option(OptionSpec.requiredWithValue("-m"))
                .arguments(1, UNLIMITED)
                .acceptsWildcard()
                .synopsis("commit -m \"message\" FILE...")
                .build();

        assertEquals(List.of(OptionSpec.requiredWithValue("-m")), commit.requiredOptions());
        assertTrue(commit.option("-m").orElseThrow().takesValue());
        assertTrue(commit.acceptsWildcard());
    }

    @Test
    void optionLookupFindsOnlyDeclaredOptions() {
        CommandContract ls = CommandContract.builder("ls")
                .option(OptionSpec.flag("-l"))
                .arguments(0, UNLIMITED)
                .acceptsWildcard()
                .synopsis("ls [-l] FILE...")
                .build();

        assertTrue(ls.option("-l").isPresent());
        assertTrue(ls.option("-x").isEmpty());
        assertTrue(ls.requiredOptions().isEmpty());
    }

    @Test
    void acceptsArgumentCountRespectsTheRange() {
        CommandContract checkout = CommandContract.builder("checkout")
                .option(OptionSpec.flag("-b"))
                .arguments(1, 1)
                .synopsis("checkout [-b] BRANCH")
                .build();

        assertFalse(checkout.acceptsArgumentCount(0));
        assertTrue(checkout.acceptsArgumentCount(1));
        assertFalse(checkout.acceptsArgumentCount(2));
    }

    @Test
    void unlimitedArgumentsAcceptAnyCountFromTheMinimum() {
        CommandContract touch = CommandContract.builder("touch")
                .arguments(1, UNLIMITED)
                .synopsis("touch FILE...")
                .build();

        assertFalse(touch.acceptsArgumentCount(0));
        assertTrue(touch.acceptsArgumentCount(1));
        assertTrue(touch.acceptsArgumentCount(1000));
    }

    @Test
    void optionsCannotBeModifiedAfterCreation() {
        List<OptionSpec> options = new ArrayList<>(List.of(OptionSpec.flag("-l")));
        CommandContract contract = new CommandContract("ls", options, 0, UNLIMITED, true, "ls [-l] FILE...");

        options.add(OptionSpec.flag("-a"));

        assertEquals(1, contract.options().size());
        assertThrows(UnsupportedOperationException.class, () -> contract.options().add(OptionSpec.flag("-a")));
    }

    @Test
    void nullOptionsBecomeAnEmptyList() {
        CommandContract contract = new CommandContract("help", null, 0, 0, false, "help");

        assertTrue(contract.options().isEmpty());
    }

    @Test
    void rejectsInvalidCommandNames() {
        assertThrows(NullPointerException.class, () -> CommandContract.builder(null).synopsis("x").build());
        assertThrows(IllegalArgumentException.class, () -> CommandContract.builder("").synopsis("x").build());
        assertThrows(IllegalArgumentException.class, () -> CommandContract.builder("my command").synopsis("x").build());
        assertThrows(IllegalArgumentException.class, () -> CommandContract.builder("-ls").synopsis("x").build());
    }

    @Test
    void rejectsDuplicateOptions() {
        assertThrows(IllegalArgumentException.class, () -> CommandContract.builder("ls")
                .option(OptionSpec.flag("-l"))
                .option(OptionSpec.flag("-l"))
                .arguments(0, UNLIMITED)
                .synopsis("ls")
                .build());
    }

    @Test
    void rejectsAnInvalidArgumentRange() {
        assertThrows(IllegalArgumentException.class,
                () -> CommandContract.builder("rm").arguments(-1, 1).synopsis("rm").build());
        assertThrows(IllegalArgumentException.class,
                () -> CommandContract.builder("rm").arguments(2, 1).synopsis("rm").build());
    }

    @Test
    void rejectsWildcardsOnACommandWithoutArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> CommandContract.builder("clear").acceptsWildcard().synopsis("clear").build());
    }

    @Test
    void rejectsAMissingOrBlankSynopsis() {
        assertThrows(IllegalArgumentException.class, () -> CommandContract.builder("help").build());
        assertThrows(IllegalArgumentException.class, () -> CommandContract.builder("help").synopsis("  ").build());
    }
}
