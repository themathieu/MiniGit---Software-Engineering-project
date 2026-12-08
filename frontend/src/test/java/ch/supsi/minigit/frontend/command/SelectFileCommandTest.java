package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class SelectFileCommandTest {

    @Test
    void asksTheControllerToSelectThatFile() {
        FileEventController receiver = mock(FileEventController.class);
        SelectFileCommand command = new SelectFileCommand(receiver, () -> Optional.of("a.txt"));

        command.execute();

        verify(receiver).selectFile("a.txt");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void withoutAFileNameNothingHappens() {
        FileEventController receiver = mock(FileEventController.class);
        SelectFileCommand command = new SelectFileCommand(receiver, Optional::empty);

        command.execute();

        verifyNoInteractions(receiver);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        FileEventController receiver = mock(FileEventController.class);

        assertThrows(NullPointerException.class, () -> new SelectFileCommand(null, Optional::empty));
        assertThrows(NullPointerException.class, () -> new SelectFileCommand(receiver, null));
    }
}
