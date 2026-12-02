package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.ExitEventController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class QuitCommandTest {

    private final ExitEventController receiver = mock(ExitEventController.class);

    @Test
    void quitIsHandedToTheController() {
        new QuitCommand(receiver).execute();

        verify(receiver).quit();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void aNullReceiverIsRejected() {
        assertThrows(NullPointerException.class, () -> new QuitCommand(null));
    }
}
