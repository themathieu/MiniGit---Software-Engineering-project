package ch.supsi.minigit.backend.application;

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

    @Test
    void aModificationThatSucceededChangedTheState() {
        OperationOutcome outcome = OperationOutcome.success("files.created", "a.txt");

        CommandResult result = CommandResult.modification(outcome);

        assertSame(outcome, result.outcome());
        assertTrue(result.stateChanged());
        assertFalse(result.hasOutput());
        assertFalse(result.clearOutput());
    }

    @Test
    void aModificationThatFailedChangedNothing() {
        CommandResult result = CommandResult.modification(OperationOutcome.error("error.file.duplicate", "a.txt"));

        assertTrue(result.outcome().isError());
        assertFalse(result.stateChanged());
    }

    @Test
    void ofSuccessAndClearChangeNothing() {
        assertFalse(CommandResult.of(OperationOutcome.success("files.created")).stateChanged());
        assertFalse(CommandResult.success(List.of("a")).stateChanged());
        assertFalse(CommandResult.clear().stateChanged());
    }

    @Test
    void aModificationRejectsANullOutcome() {
        assertThrows(NullPointerException.class, () -> CommandResult.modification(null));
    }
}
