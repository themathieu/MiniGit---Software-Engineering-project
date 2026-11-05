package ch.supsi.minigit.backend.application;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FileContentResultTest {

    @Test
    void ofHoldsTheContentAndNoError() {
        FileContentResult result = FileContentResult.of("hello");

        assertTrue(result.success());
        assertEquals(Optional.of("hello"), result.content());
        assertTrue(result.error().isEmpty());
    }

    @Test
    void anEmptyContentIsAValidContent() {
        assertEquals(Optional.of(""), FileContentResult.of("").content());
    }

    @Test
    void errorHoldsTheOutcomeAndNoContent() {
        OperationOutcome outcome = OperationOutcome.error("error.file.unknown", "a.txt");

        FileContentResult result = FileContentResult.error(outcome);

        assertFalse(result.success());
        assertTrue(result.content().isEmpty());
        assertSame(outcome, result.error().orElseThrow());
    }

    @Test
    void ofRejectsANullContent() {
        assertThrows(NullPointerException.class, () -> FileContentResult.of(null));
    }

    @Test
    void errorRejectsANullOutcome() {
        assertThrows(NullPointerException.class, () -> FileContentResult.error(null));
    }

    @Test
    void errorRejectsASuccessfulOutcome() {
        assertThrows(IllegalArgumentException.class,
                () -> FileContentResult.error(OperationOutcome.success("files.created")));
    }
}