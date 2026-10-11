package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewRepositoryEventCommandTest {

    @Test
    void executeCallsReceiverWithRepositoryName() {
        List<String> calls = new ArrayList<>();
        RepositoryEventController fakeReceiver = name -> calls.add(name);
        NewRepositoryCommand command = new NewRepositoryCommand(fakeReceiver);
        command.setRepositoryName("mio-progetto");
        command.execute();
        assertEquals(List.of("mio-progetto"), calls);
    }
    @Test
    void executeDoesNothingWhenRepositoryNameIsNull() {
        List<String> calls = new ArrayList<>();
        RepositoryEventController fakeReceiver = name -> calls.add(name);
        NewRepositoryCommand command = new NewRepositoryCommand(fakeReceiver);
        command.execute();
        assertTrue(calls.isEmpty());
    }
}
