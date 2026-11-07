package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.VersionControlEventController;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CommitCommandTest {

    private final VersionControlEventController receiver = mock(VersionControlEventController.class);

    @Test
    void executeAsksTheControllerToCommitTheRequestOfTheDialog() {
        CommitCommand command = new CommitCommand(receiver,
                () -> Optional.of(new CommitRequest("first", List.of("a.txt", "b.txt"))));

        command.execute();

        verify(receiver).commit("first", List.of("a.txt", "b.txt"));
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void executeDoesNothingWhenTheUserCancelsTheDialog() {
        CommitCommand command = new CommitCommand(receiver, Optional::empty);

        command.execute();

        verifyNoInteractions(receiver);
    }

    // no check in the command: the backend refuses it and the feedback bar shows why
    @Test
    void anEmptyMessageAndAnEmptySelectionAreForwardedToTheBackend() {
        CommitCommand command = new CommitCommand(receiver, () -> Optional.of(new CommitRequest("", List.of())));

        command.execute();

        verify(receiver).commit("", List.of());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new CommitCommand(null, Optional::empty));
        assertThrows(NullPointerException.class, () -> new CommitCommand(receiver, null));
    }
}
