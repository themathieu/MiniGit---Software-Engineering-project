package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecuteUserCommandCommandTest {

    private static final class RecordingController implements CommandEventController {
        private final List<String> executed = new ArrayList<>();

        @Override
        public void executeCommand(String command) {
            this.executed.add(command);
        }

        @Override
        public List<String> commandSynopses() {
            return List.of();
        }
    }

    @Test
    void theSuppliedCommandIsHandedToTheController() {
        RecordingController receiver = new RecordingController();

        new ExecuteUserCommandCommand(receiver, () -> Optional.of("touch a.txt")).execute();

        assertEquals(List.of("touch a.txt"), receiver.executed);
    }

    @Test
    void anEmptySupplierDoesNothing() {
        RecordingController receiver = new RecordingController();

        new ExecuteUserCommandCommand(receiver, Optional::empty).execute();

        assertTrue(receiver.executed.isEmpty());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        RecordingController receiver = new RecordingController();

        assertThrows(NullPointerException.class, () -> new ExecuteUserCommandCommand(null, Optional::empty));
        assertThrows(NullPointerException.class, () -> new ExecuteUserCommandCommand(receiver, null));
    }
}
