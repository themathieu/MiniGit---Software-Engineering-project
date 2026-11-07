package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class EditFileCommandTest {

    @Test
    void asksTheControllerToEditTheCurrentFile() {
        FileEventController receiver = mock(FileEventController.class);

        new EditFileCommand(receiver).execute();

        verify(receiver).editFile();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void aNullReceiverIsRejected() {
        assertThrows(NullPointerException.class, () -> new EditFileCommand(null));
    }
}