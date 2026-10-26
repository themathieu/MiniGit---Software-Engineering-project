package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandResultTest {

    @Test
    void ofKeepsTheOutcomeAndHasNoOutput() {
        OperationOutcome outcome = OperationOutcome.error("error.name.blank");

        CommandResult result = CommandResult.of(outcome);

        assertSame(outcome, result.outcome());
        assertFalse(result.hasOutput());
    }

    @Test
    void successHasASuccessfulOutcomeAndTheOutput() {
        CommandResult result = CommandResult.success(List.of("a", "b"));

        assertTrue(result.outcome().success());
        assertEquals(List.of("a", "b"), result.output());
        assertTrue(result.hasOutput());
    }

    @Test
    void theOutputCannotBeModified() {
        List<String> lines = new ArrayList<>(List.of("a"));
        CommandResult result = CommandResult.success(lines);

        lines.add("b");

        assertEquals(List.of("a"), result.output());
        assertThrows(UnsupportedOperationException.class, () -> result.output().add("c"));
    }

    @Test
    void rejectsANullOutcome() {
        assertThrows(NullPointerException.class, () -> CommandResult.of(null));
    }


    @Test
    void clearIsASuccessThatClearsTheOutput() {
        CommandResult result = CommandResult.clear();

        assertTrue(result.outcome().success());
        assertTrue(result.clearOutput());
        assertFalse(result.hasOutput());
    }

    @Test
    void ofAndSuccessDoNotClearTheOutput() {
        assertFalse(CommandResult.of(OperationOutcome.error("error.name.blank")).clearOutput());
        assertFalse(CommandResult.success(List.of("a")).clearOutput());
    }
}