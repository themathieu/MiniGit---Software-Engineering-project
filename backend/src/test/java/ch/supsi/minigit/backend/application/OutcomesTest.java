package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OutcomesTest {

    @Test
    void errorOfKeepsTheKeyAndTheParametersOfTheDomainError() {
        OperationOutcome outcome = Outcomes.errorOf(new DomainException("error.repository.exists", "project.json"));

        assertTrue(outcome.isError());
        assertEquals("error.repository.exists", outcome.messageKey());
        assertEquals(List.of("project.json"), outcome.parameters());
    }
}

