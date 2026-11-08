package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class SaveFileCommandTest {

    @Test
    void asksTheControllerToSaveTheCurrentFile() {
        FileEventController receiver = mock(FileEventController.class);

        new SaveFileCommand(receiver).execute();

        verify(receiver).saveFile();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void aNullReceiverIsRejected() {
        assertThrows(NullPointerException.class, () -> new SaveFileCommand(null));
    }
}
