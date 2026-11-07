package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class SelectFileCommandTest {

    @Test
    void asksTheControllerToSelectThatFile() {
        FileEventController receiver = mock(FileEventController.class);
        SelectFileCommand command = new SelectFileCommand(receiver);

        command.setFileName("a.txt");
        command.execute();

        verify(receiver).selectFile("a.txt");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void withoutAFileNameNothingHappens() {
        FileEventController receiver = mock(FileEventController.class);
        SelectFileCommand command = new SelectFileCommand(receiver);

        command.execute();

        verifyNoInteractions(receiver);
    }

    @Test
    void aNullReceiverIsRejected() {
        assertThrows(NullPointerException.class, () -> new SelectFileCommand(null));
    }
}