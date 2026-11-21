package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.frontend.model.PreferencesEventHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreferencesControllerTest {

    private final PreferencesEventHandler model = mock(PreferencesEventHandler.class);
    private final PreferencesController controller = new PreferencesController(model);

    @Test
    void theCurrentPreferencesComeFromTheModel() {
        PreferencesInfo saved = new PreferencesInfo("it", "database");
        when(model.currentPreferences()).thenReturn(saved);

        assertEquals(saved, controller.currentPreferences());
    }

    @Test
    void savingIsDelegatedToTheModel() {
        PreferencesInfo chosen = new PreferencesInfo("en", "filesystem");

        controller.savePreferences(chosen);

        verify(model).savePreferences(chosen);
    }

    @Test
    void aNullModelIsRejected() {
        assertThrows(NullPointerException.class, () -> new PreferencesController(null));
    }
}