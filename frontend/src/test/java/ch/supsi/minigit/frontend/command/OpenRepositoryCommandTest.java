package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OpenRepositoryCommandTest {

    @Test
    void theChosenLocationIsHandedToTheController() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);

        new OpenRepositoryCommand(receiver, () -> Optional.of("project.json")).execute();

        verify(receiver).openRepository("project.json");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void aCancelledDialogDoesNothing() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);

        new OpenRepositoryCommand(receiver, Optional::empty).execute();

        verifyNoInteractions(receiver);
    }

    // a blank location is not filtered here: the backend refuses it and the feedback bar shows the error
    @Test
    void aBlankLocationIsPassedOnSoThatTheBackendCanRefuseIt() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);

        new OpenRepositoryCommand(receiver, () -> Optional.of(" ")).execute();

        verify(receiver).openRepository(" ");
    }

    @Test
    void nullCollaboratorsAreRejected() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);

        assertThrows(NullPointerException.class, () -> new OpenRepositoryCommand(null, Optional::empty));
        assertThrows(NullPointerException.class, () -> new OpenRepositoryCommand(receiver, null));
    }
}
