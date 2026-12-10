package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.operation.RepositoryOperations;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StartupCheckTest {

    private static final MessageProvider MESSAGES = (key, parameters) -> key + " " + parameters;

    private final RepositoryOperations repositories = mock(RepositoryOperations.class);
    private final ByteArrayOutputStream printed = new ByteArrayOutputStream();
    private final StartupCheck check =
            new StartupCheck(repositories, MESSAGES, new PrintStream(printed, true, StandardCharsets.UTF_8));

    private String console() {
        return printed.toString(StandardCharsets.UTF_8);
    }

    @Test
    void anAvailablePersistenceLetsTheClientStartAndPrintsNothing() {
        when(repositories.checkPersistence()).thenReturn(OperationOutcome.success("persistence.available"));

        assertTrue(check.passes());
        assertEquals("", console());
    }

    @Test
    void anUnavailablePersistenceStopsTheClientAndPrintsTheTranslatedReason() {
        when(repositories.checkPersistence())
                .thenReturn(OperationOutcome.error("error.persistence.filesystem.unavailable", "/home/x/.minigit/repositories"));

        assertFalse(check.passes());
        assertEquals("error.persistence.filesystem.unavailable [/home/x/.minigit/repositories]" + System.lineSeparator(), console());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        PrintStream console = new PrintStream(printed);

        assertThrows(NullPointerException.class, () -> new StartupCheck(null, MESSAGES, console));
        assertThrows(NullPointerException.class, () -> new StartupCheck(repositories, null, console));
        assertThrows(NullPointerException.class, () -> new StartupCheck(repositories, MESSAGES, null));
    }
}
