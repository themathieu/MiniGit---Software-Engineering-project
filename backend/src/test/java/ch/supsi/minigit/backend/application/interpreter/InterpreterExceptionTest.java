package ch.supsi.minigit.backend.application.interpreter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InterpreterExceptionTest {

    @Test
    void carriesTheMessageKeyAndTheParameters() {
        InterpreterException e = new InterpreterException("error.command.unknown", "foo");

        assertEquals("error.command.unknown", e.getMessageKey());
        assertEquals(List.of("foo"), e.getParameters());
        assertEquals("error.command.unknown", e.getMessage());
    }

    @Test
    void hasNoParametersWhenNoneAreGiven() {
        InterpreterException e = new InterpreterException("error.command.quote.unclosed");

        assertEquals(List.of(), e.getParameters());
    }

}
