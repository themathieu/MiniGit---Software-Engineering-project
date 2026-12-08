package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DeleteFileCommandTest {

    @Test
    void confirmedDeletionAsksTheControllerToDeleteThatFile() {
        FileEventController receiver = mock(FileEventController.class);
        DeleteFileCommand command = new DeleteFileCommand(receiver, () -> Optional.of("a.txt"), name -> true);

        command.execute();

        verify(receiver).deleteFile("a.txt");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void theConfirmationIsAskedForTheSelectedFile() {
        List<String> asked = new ArrayList<>();
        DeleteFileCommand command = new DeleteFileCommand(
                mock(FileEventController.class), () -> Optional.of("a.txt"), asked::add);

        command.execute();

        assertEquals(List.of("a.txt"), asked);
    }

    @Test
    void aDeclinedConfirmationDeletesNothing() {
        FileEventController receiver = mock(FileEventController.class);
        DeleteFileCommand command = new DeleteFileCommand(receiver, () -> Optional.of("a.txt"), name -> false);

        command.execute();

        verifyNoInteractions(receiver);
    }

    @Test
    void withoutASelectedFileNothingHappens() {
        FileEventController receiver = mock(FileEventController.class);
        List<String> asked = new ArrayList<>();
        DeleteFileCommand command = new DeleteFileCommand(receiver, Optional::empty, asked::add);

        command.execute();

        verifyNoInteractions(receiver);
        assertEquals(List.of(), asked);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        FileEventController receiver = mock(FileEventController.class);

        assertThrows(NullPointerException.class, () -> new DeleteFileCommand(null, Optional::empty, name -> true));
        assertThrows(NullPointerException.class, () -> new DeleteFileCommand(receiver, null, name -> true));
        assertThrows(NullPointerException.class, () -> new DeleteFileCommand(receiver, Optional::empty, null));
    }
}
