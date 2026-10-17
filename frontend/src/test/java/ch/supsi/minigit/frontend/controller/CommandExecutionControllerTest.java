package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandExecutionControllerTest {

    @Test
    void executeCommandCallsTheModelAndThenNotifiesTheViews() {
        List<String> calls = new ArrayList<>();
        CommandEventHandler model = command -> calls.add("model:" + command);
        CommandExecutionController controller = new CommandExecutionController(model);
        controller.initialize(List.of(() -> calls.add("view1"), () -> calls.add("view2")));

        controller.executeCommand("branch -l");

        assertEquals(List.of("model:branch -l", "view1", "view2"), calls);
    }

    @Test
    void executeCommandWorksBeforeTheViewsAreInitialized() {
        CommandExecutionController controller = new CommandExecutionController(command -> {});

        assertDoesNotThrow(() -> controller.executeCommand("help"));
    }
}