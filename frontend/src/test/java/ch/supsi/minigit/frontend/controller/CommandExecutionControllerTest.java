package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Test
    void theSynopsesComeFromTheModel() {
        CommandEventHandler model = mock(CommandEventHandler.class);
        when(model.commandSynopses()).thenReturn(List.of("clear", "help"));
        CommandExecutionController controller = new CommandExecutionController(model);

        assertEquals(List.of("clear", "help"), controller.commandSynopses());
    }
}