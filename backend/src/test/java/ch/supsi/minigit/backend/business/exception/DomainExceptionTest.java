package ch.supsi.minigit.backend.business.exception;

import org.junit.jupiter.api.Test;

import java.io.IOException;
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

    @Test
    void hasNoCauseWhenNoneIsGiven() {
        assertNull(new DomainException("error.command.unknown", "foo").getCause());
    }

    @Test
    void keepsTheCauseTheMessageKeyAndTheParameters() {
        IOException cause = new IOException("disk full");

        DomainException e = new DomainException(cause, "error.repository.store", "project.json");

        assertSame(cause, e.getCause());
        assertEquals("error.repository.store", e.getMessageKey());
        assertEquals(List.of("project.json"), e.getParameters());
        assertEquals("error.repository.store", e.getMessage());
    }

    @Test
    void aNullParameterIsRefusedWithAClearMessage() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new DomainException("error.file.unknown", (Object) null));

        assertEquals(MessageParameters.NULL_PARAMETER, e.getMessage());
    }
}
