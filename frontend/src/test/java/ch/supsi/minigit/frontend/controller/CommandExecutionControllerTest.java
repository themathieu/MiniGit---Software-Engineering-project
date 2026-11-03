package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class CommandExecutionControllerTest {

    @Test
    void executeCommandPassesTheTypedLineToTheModel() {
        CommandEventHandler model = mock(CommandEventHandler.class);
        CommandExecutionController controller = new CommandExecutionController(model);

        controller.executeCommand("branch -l");

        verify(model).executeCommand("branch -l");
        verifyNoMoreInteractions(model);
    }
}