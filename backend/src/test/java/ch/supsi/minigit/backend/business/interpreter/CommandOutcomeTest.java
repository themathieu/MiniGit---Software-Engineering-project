package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exception.MessageParameters;
import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandOutcomeTest {

    @Test
    void modificationIsASuccessThatChangesTheState() {
        CommandOutcome outcome = CommandOutcome.modification();

        assertTrue(outcome.success());
        assertTrue(outcome.stateChanged());
        assertEquals(CommandOutcome.SUCCESS_KEY, outcome.messageKey());
        assertFalse(outcome.hasOutput());
        assertFalse(outcome.clearOutput());
    }

    @Test
    void successCarriesTheOutputAndChangesNothing() {
        CommandOutcome outcome = CommandOutcome.success(List.of("a", "b"));

        assertTrue(outcome.success());
        assertFalse(outcome.stateChanged());
        assertEquals(List.of("a", "b"), outcome.output());
        assertTrue(outcome.hasOutput());
    }

    @Test
    void clearAsksToClearTheOutputAndChangesNothing() {
        CommandOutcome outcome = CommandOutcome.clear();

        assertTrue(outcome.success());
        assertTrue(outcome.clearOutput());
        assertFalse(outcome.stateChanged());
    }

    @Test
    void errorCarriesTheKeyAndTheParametersAndChangesNothing() {
        CommandOutcome outcome = CommandOutcome.error("error.file.unknown", "a.txt");

        assertFalse(outcome.success());
        assertFalse(outcome.stateChanged());
        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertFalse(outcome.hasOutput());
    }

    @Test
    void errorOfKeepsTheKeyAndTheParametersOfTheDomainError() {
        CommandOutcome outcome = CommandOutcome.errorOf(new DomainException("error.file.unknown", "a.txt"));

        assertFalse(outcome.success());
        assertFalse(outcome.stateChanged());
        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
    }

    @Test
    void theKeyIsRequired() {
        assertThrows(NullPointerException.class, () -> CommandOutcome.error(null));
        assertThrows(IllegalArgumentException.class, () -> CommandOutcome.error(" "));
    }

    @Test
    void aFailedCommandCannotChangeTheState() {
        assertThrows(IllegalArgumentException.class,
                () -> new CommandOutcome(false, "error.x", List.of(), List.of(), false, true));
    }

    @Test
    void nullListsBecomeEmpty() {
        CommandOutcome outcome = new CommandOutcome(true, "k", null, null, false, false);

        assertEquals(List.of(), outcome.parameters());
        assertEquals(List.of(), outcome.output());
    }

    @Test
    void aNullParameterIsRefusedWithAClearMessage() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> CommandOutcome.error("error.file.unknown", (Object) null));

        assertEquals(MessageParameters.NULL_PARAMETER, e.getMessage());
    }
}
