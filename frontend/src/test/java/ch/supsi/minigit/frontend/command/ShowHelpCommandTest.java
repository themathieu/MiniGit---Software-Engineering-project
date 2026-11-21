package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShowHelpCommandTest {

    private final CommandEventController receiver = mock(CommandEventController.class);

    @Test
    void thePopupShowsTheSynopsesOfTheCommands() {
        when(receiver.commandSynopses()).thenReturn(List.of("clear", "help", "touch FILE..."));
        List<List<String>> shown = new ArrayList<>();

        new ShowHelpCommand(receiver, shown::add).execute();

        assertEquals(List.of(List.of("clear", "help", "touch FILE...")), shown);
        verify(receiver).commandSynopses();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> new ShowHelpCommand(null, lines -> {}));
        assertThrows(NullPointerException.class, () -> new ShowHelpCommand(receiver, null));
    }
}