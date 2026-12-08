package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class NewFileCommandTest {
    @Test
    void executeCallsReceiverWhenNameIsProvided() {
        FileEventController receiver = mock(FileEventController.class);
        NewFileCommand cmd = new NewFileCommand(receiver, () -> Optional.of("test.txt"));
        cmd.execute();
        verify(receiver).createNewFile("test.txt");
        verifyNoMoreInteractions(receiver);
    }
    @Test
    void executeDoesNothingWhenUserCancelsDialog() {
        FileEventController receiver = mock(FileEventController.class);
        NewFileCommand cmd = new NewFileCommand(receiver, Optional::empty);
        cmd.execute();
        verifyNoInteractions(receiver);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        FileEventController receiver = mock(FileEventController.class);
        assertThrows(NullPointerException.class, () -> new NewFileCommand(null, Optional::empty));
        assertThrows(NullPointerException.class, () -> new NewFileCommand(receiver, null));
    }
}
