package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DeleteFileCommandTest {

    @Test
    void confirmedDeletionAsksTheControllerToDeleteThatFile() {
        FileEventController receiver = mock(FileEventController.class);
        DeleteFileCommand command = new DeleteFileCommand(receiver, name -> true);

        command.setFileName("a.txt");
        command.execute();

        verify(receiver).deleteFile("a.txt");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void theConfirmationIsAskedForTheSelectedFile() {
        List<String> asked = new ArrayList<>();
        DeleteFileCommand command = new DeleteFileCommand(mock(FileEventController.class), name -> asked.add(name));

        command.setFileName("a.txt");
        command.execute();

        assertEquals(List.of("a.txt"), asked);
    }

    @Test
    void aDeclinedConfirmationDeletesNothing() {
        FileEventController receiver = mock(FileEventController.class);
        DeleteFileCommand command = new DeleteFileCommand(receiver, name -> false);

        command.setFileName("a.txt");
        command.execute();

        verifyNoInteractions(receiver);
    }

    @Test
    void withoutASelectedFileNothingHappens() {
        FileEventController receiver = mock(FileEventController.class);
        List<String> asked = new ArrayList<>();
        DeleteFileCommand command = new DeleteFileCommand(receiver, name -> asked.add(name));

        command.execute();

        verifyNoInteractions(receiver);
        assertEquals(List.of(), asked);
    }
}
