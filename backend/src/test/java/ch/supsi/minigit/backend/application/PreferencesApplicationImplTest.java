package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.PreferencesService;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreferencesApplicationImplTest {

    private static PreferencesApplication withLanguage(Language language) {
        PreferencesService service = mock(PreferencesService.class);
        when(service.getPreferences()).thenReturn(new Preferences(language, PersistenceType.FILESYSTEM));
        return new PreferencesApplicationImpl(service);
    }

    @Test
    void theLanguageIsGivenAsItsLowercaseCode() {
        assertEquals("en", withLanguage(Language.EN).languageCode());
        assertEquals("it", withLanguage(Language.IT).languageCode());
    }

    @Test
    void aNullServiceIsRejected() {
        assertThrows(NullPointerException.class, () -> new PreferencesApplicationImpl(null));
    }
}