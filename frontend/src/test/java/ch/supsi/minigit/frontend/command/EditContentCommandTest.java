package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class EditContentCommandTest {

    @Test
    void givesTheTextOfTheEditorToTheController() {
        FileEventController receiver = mock(FileEventController.class);
        EditContentCommand command = new EditContentCommand(receiver);

        command.setContent("hello");
        command.execute();

        verify(receiver).editContent("hello");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void anEmptyTextIsAValidContent() {
        FileEventController receiver = mock(FileEventController.class);
        EditContentCommand command = new EditContentCommand(receiver);

        command.setContent("");
        command.execute();

        verify(receiver).editContent("");
    }

    @Test
    void withoutAContentNothingHappens() {
        FileEventController receiver = mock(FileEventController.class);

        new EditContentCommand(receiver).execute();

        verifyNoInteractions(receiver);
    }

    @Test
    void aNullReceiverIsRejected() {
        assertThrows(NullPointerException.class, () -> new EditContentCommand(null));
    }
}