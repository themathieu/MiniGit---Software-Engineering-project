package ch.supsi.minigit.frontend.command;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewFileCommandTest {
    @Test
    void executeCallsReceiverWhenNameIsProvided() {
        List<String> created = new ArrayList<>();
        NewFileCommand cmd = new NewFileCommand(created::add, () -> Optional.of("test.txt"));
        cmd.execute();
        assertEquals(List.of("test.txt"), created);
    }
    @Test
    void executeDoesNothingWhenUserCancelsDialog() {
        List<String> created = new ArrayList<>();
        NewFileCommand cmd = new NewFileCommand(created::add, Optional::empty);
        cmd.execute();
        assertTrue(created.isEmpty());
    }
}
