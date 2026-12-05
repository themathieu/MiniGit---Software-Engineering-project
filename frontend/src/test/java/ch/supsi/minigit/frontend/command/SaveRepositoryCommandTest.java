package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class SaveRepositoryCommandTest {

    private final RepositoryEventController receiver = mock(RepositoryEventController.class);
    private final Command saveAs = mock(Command.class);

    @Test
    void aRepositoryAlreadySavedIsSavedAgainWithoutAskingTheLocation() {
        when(receiver.hasSaveLocation()).thenReturn(true);

        new SaveRepositoryCommand(receiver, saveAs).execute();

        verify(receiver).saveRepository();
        verifyNoInteractions(saveAs);
    }

    @Test
    void aRepositoryNeverSavedIsSavedAs() {
        when(receiver.hasSaveLocation()).thenReturn(false);

        new SaveRepositoryCommand(receiver, saveAs).execute();

        verify(saveAs).execute();
        verify(receiver, never()).saveRepository();
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new SaveRepositoryCommand(null, saveAs));
        assertThrows(NullPointerException.class, () -> new SaveRepositoryCommand(receiver, null));
    }
}
