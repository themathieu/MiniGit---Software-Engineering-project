package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NewRepositoryEventCommandTest {

    @Test
    void executeAsksTheReceiverToCreateARepository() {
        List<String> calls = new ArrayList<>();
        RepositoryEventController fakeReceiver = () -> calls.add("createRepository");
        NewRepositoryCommand command = new NewRepositoryCommand(fakeReceiver);

        command.execute();

        assertEquals(List.of("createRepository"), calls);
    }

    @Test
    void eachExecutionCreatesANewRepository() {
        List<String> calls = new ArrayList<>();
        NewRepositoryCommand command = new NewRepositoryCommand(() -> calls.add("createRepository"));

        command.execute();
        command.execute();

        assertEquals(List.of("createRepository", "createRepository"), calls);
    }
}
