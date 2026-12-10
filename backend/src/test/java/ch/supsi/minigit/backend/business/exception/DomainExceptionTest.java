package ch.supsi.minigit.backend.business.exception;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DomainExceptionTest {

    @Test
    void carriesTheMessageKeyAndTheParameters() {
        DomainException e = new DomainException("error.command.unknown", "foo");

        assertEquals("error.command.unknown", e.getMessageKey());
        assertEquals(List.of("foo"), e.getParameters());
        assertEquals("error.command.unknown", e.getMessage());
    }

    @Test
    void hasNoParametersWhenNoneAreGiven() {
        DomainException e = new DomainException("error.command.quote.unclosed");

        assertEquals(List.of(), e.getParameters());
    }
}
