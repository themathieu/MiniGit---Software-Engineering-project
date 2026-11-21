package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EditPreferencesCommandTest {

    private final PreferencesEventController receiver = mock(PreferencesEventController.class);
    private final PreferencesInfo current = new PreferencesInfo("en", "filesystem");

    @Test
    void theDialogShowsTheCurrentPreferencesAndTheChosenOnesAreSaved() {
        PreferencesInfo chosen = new PreferencesInfo("it", "database");
        when(receiver.currentPreferences()).thenReturn(current);
        List<PreferencesInfo> shown = new ArrayList<>();

        new EditPreferencesCommand(receiver, preferences -> {
            shown.add(preferences);
            return Optional.of(chosen);
        }).execute();

        assertEquals(List.of(current), shown);
        verify(receiver).savePreferences(chosen);
    }

    @Test
    void nothingIsSavedWhenTheDialogIsCancelled() {
        when(receiver.currentPreferences()).thenReturn(current);

        new EditPreferencesCommand(receiver, preferences -> Optional.empty()).execute();

        verify(receiver).currentPreferences();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> new EditPreferencesCommand(null, p -> Optional.empty()));
        assertThrows(NullPointerException.class, () -> new EditPreferencesCommand(receiver, null));
    }
}