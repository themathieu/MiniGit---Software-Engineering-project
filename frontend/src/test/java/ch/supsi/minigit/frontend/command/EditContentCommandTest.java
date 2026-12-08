package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class EditContentCommandTest {

    @Test
    void givesTheTextOfTheEditorToTheController() {
        FileEventController receiver = mock(FileEventController.class);
        EditContentCommand command = new EditContentCommand(receiver, () -> Optional.of("hello"));

        command.execute();

        verify(receiver).editContent("hello");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void anEmptyTextIsAValidContent() {
        FileEventController receiver = mock(FileEventController.class);
        EditContentCommand command = new EditContentCommand(receiver, () -> Optional.of(""));

        command.execute();

        verify(receiver).editContent("");
    }

    @Test
    void withoutAContentNothingHappens() {
        FileEventController receiver = mock(FileEventController.class);

        new EditContentCommand(receiver, Optional::empty).execute();

        verifyNoInteractions(receiver);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        FileEventController receiver = mock(FileEventController.class);

        assertThrows(NullPointerException.class, () -> new EditContentCommand(null, Optional::empty));
        assertThrows(NullPointerException.class, () -> new EditContentCommand(receiver, null));
    }
}
