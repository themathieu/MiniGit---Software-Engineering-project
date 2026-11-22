package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

public class NewRepositoryEventCommandTest {

    @Test
    void executeAsksTheReceiverToCreateARepository() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);
        new NewRepositoryCommand(receiver).execute();

        verify(receiver).createRepository();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void eachExecutionCreatesANewRepository() {
        RepositoryEventController receiver = mock(RepositoryEventController.class);
        NewRepositoryCommand command = new NewRepositoryCommand(receiver);

        command.execute();
        command.execute();

        verify(receiver, times(2)).createRepository();
        verifyNoMoreInteractions(receiver);
    }
}