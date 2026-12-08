package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.interpreter.CommandOutcome;
import ch.supsi.minigit.backend.business.interpreter.CommandService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CommandApplicationImplTest {

    private static CommandApplication applicationAnswering(Optional<CommandOutcome> outcome) {
        CommandService service = line -> outcome;
        return new CommandApplicationImpl(service);
    }

    @Test
    void aBlankLineHoldsNoCommand() {
        assertTrue(applicationAnswering(Optional.empty()).execute(" ").isEmpty());
    }

    @Test
    void aSuccessfulModificationBecomesASuccessResultThatChangesTheState() {
        CommandResult result = applicationAnswering(Optional.of(CommandOutcome.modification())).execute("touch a").orElseThrow();

        assertEquals(CommandResult.modification(OperationOutcome.success(CommandResult.SUCCESS_KEY)), result);
    }

    @Test
    void theOutputAndTheClearFlagAreKept() {
        CommandResult output = applicationAnswering(Optional.of(CommandOutcome.success(List.of("a", "b")))).execute("help").orElseThrow();
        CommandResult clear = applicationAnswering(Optional.of(CommandOutcome.clear())).execute("clear").orElseThrow();

        assertEquals(List.of("a", "b"), output.output());
        assertFalse(output.clearOutput());
        assertTrue(clear.clearOutput());
        assertEquals(CommandResult.clear(), clear);
    }

    @Test
    void anErrorKeepsItsKeyAndParametersAndChangesNothing() {
        CommandResult result = applicationAnswering(Optional.of(CommandOutcome.error("error.file.unknown", "a.txt"))).execute("rm a.txt").orElseThrow();

        assertEquals(OperationOutcome.error("error.file.unknown", "a.txt"), result.outcome());
        assertFalse(result.stateChanged());
        assertFalse(result.hasOutput());
    }

    @Test
    void theLineIsHandedOverUnchanged() {
        StringBuilder received = new StringBuilder();
        CommandApplication application = new CommandApplicationImpl(line -> {
            received.append(line);
            return Optional.empty();
        });

        application.execute("commit -m \"x y\" a.txt");

        assertEquals("commit -m \"x y\" a.txt", received.toString());
    }

    @Test
    void theCommandServiceIsRequired() {
        assertThrows(NullPointerException.class, () -> new CommandApplicationImpl(null));
    }
}
