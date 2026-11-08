package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ResetFileCommandTest {

    private final FileEventController receiver = mock(FileEventController.class);

    @Test
    void resetsTheFileWhenTheUserConfirms() {
        new ResetFileCommand(receiver, () -> true).execute();

        verify(receiver).resetFile();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void doesNothingWhenTheUserCancels() {
        new ResetFileCommand(receiver, () -> false).execute();

        verifyNoInteractions(receiver);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new ResetFileCommand(null, () -> true));
        assertThrows(NullPointerException.class, () -> new ResetFileCommand(receiver, null));
    }
}
