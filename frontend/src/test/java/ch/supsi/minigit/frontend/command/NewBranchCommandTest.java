package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.mockito.Mockito.*;

class NewBranchCommandTest {

    @Test
    void executeAsksTheControllerWhenNameIsProvided() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);
        new NewBranchCommand(receiver, () -> Optional.of("dev")).execute();

        verify(receiver).createBranch("dev");
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void executeDoesNothingWhenTheUserCancelsTheDialog() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);
        new NewBranchCommand(receiver, Optional::empty).execute();

        verifyNoInteractions(receiver);
    }

    // a blank name is not filtered here: the backend refuses it and the feedback bar shows the error
    @Test
    void aBlankNameIsPassedOnSoThatTheBackendCanRefuseIt() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);
        new NewBranchCommand(receiver, () -> Optional.of("  ")).execute();

        verify(receiver).createBranch("  ");
    }
}
