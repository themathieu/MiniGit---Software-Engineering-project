package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.exception.MessageParameters;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OperationOutcomeTest {

    @Test
    void successOutcomeHasKeyAndParameters() {
        OperationOutcome outcome = OperationOutcome.success("repository.created", "myRepo");

        assertTrue(outcome.success());
        assertFalse(outcome.isError());
        assertEquals("repository.created", outcome.messageKey());
        assertEquals(List.of("myRepo"), outcome.parameters());
    }

    @Test
    void errorOutcomeIsNotSuccess() {
        OperationOutcome outcome = OperationOutcome.error("repository.name.invalid");

        assertFalse(outcome.success());
        assertTrue(outcome.isError());
        assertTrue(outcome.parameters().isEmpty());
    }

    @Test
    void parametersAreImmutable() {
        OperationOutcome outcome = OperationOutcome.success("key", "a");
        assertThrows(UnsupportedOperationException.class, () -> outcome.parameters().add("b"));
    }

    @Test
    void nullParametersBecomeEmptyList() {
        assertTrue(new OperationOutcome(true, "key", null).parameters().isEmpty());
    }

    @Test
    void rejectsNullOrBlankKey() {
        assertThrows(NullPointerException.class, () -> OperationOutcome.success(null));
        assertThrows(IllegalArgumentException.class, () -> OperationOutcome.error("  "));
    }

    @Test
    void aNullParameterIsRefusedWithAClearMessage() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> OperationOutcome.success("files.created", "a.txt", null));

        assertEquals(MessageParameters.NULL_PARAMETER, e.getMessage());
    }
}
