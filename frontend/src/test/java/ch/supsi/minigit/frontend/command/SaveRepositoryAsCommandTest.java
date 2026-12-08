package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class SaveRepositoryAsCommandTest {

    @Test
    void theChosenLocationIsHandedToTheController() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);

        new SaveRepositoryAsCommand(receiver, () -> Optional.of("project")).execute();

        verify(receiver).saveRepositoryAs("project");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void aCancelledDialogDoesNothing() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);

        new SaveRepositoryAsCommand(receiver, Optional::empty).execute();

        verifyNoInteractions(receiver);
    }

    // a blank location is not filtered here: the backend refuses it and the feedback bar shows the error
    @Test
    void aBlankLocationIsPassedOnSoThatTheBackendCanRefuseIt() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);

        new SaveRepositoryAsCommand(receiver, () -> Optional.of(" ")).execute();

        verify(receiver).saveRepositoryAs(" ");
    }

    @Test
    void nullCollaboratorsAreRejected() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);

        assertThrows(NullPointerException.class, () -> new SaveRepositoryAsCommand(null, Optional::empty));
        assertThrows(NullPointerException.class, () -> new SaveRepositoryAsCommand(receiver, null));
    }
}
