package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DeleteCurrentFileCommandTest {

    private final FileEventController receiver = mock(FileEventController.class);

    @Test
    void deletesTheCurrentFileWhenTheUserConfirms() {
        new DeleteCurrentFileCommand(receiver, () -> true).execute();

        verify(receiver).deleteCurrentFile();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void doesNothingWhenTheUserCancels() {
        new DeleteCurrentFileCommand(receiver, () -> false).execute();

        verifyNoInteractions(receiver);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new DeleteCurrentFileCommand(null, () -> true));
        assertThrows(NullPointerException.class, () -> new DeleteCurrentFileCommand(receiver, null));
    }
}
