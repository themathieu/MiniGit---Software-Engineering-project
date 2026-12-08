package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.PreferencesService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreferencesApplicationImplTest {

    private final PreferencesService service = mock(PreferencesService.class);
    private final PreferencesApplication application = new PreferencesApplicationImpl(service);

    @Test
    void theLanguageInUseIsGivenAsItsLowercaseCode() {
        when(service.getPreferences()).thenReturn(new Preferences(Language.IT, PersistenceType.FILESYSTEM));

        assertEquals("it", application.languageCode());
    }

    @Test
    void thePersistenceInUseIsGivenAsItsLowercaseCodeNotTheSavedOne() {
        when(service.getPreferences()).thenReturn(new Preferences(Language.EN, PersistenceType.DATABASE));
        when(service.getSavedPreferences()).thenReturn(new Preferences(Language.EN, PersistenceType.FILESYSTEM));

        assertEquals(PreferencesApplication.DATABASE_PERSISTENCE, application.persistenceCode());
    }

    @Test
    void theDatabaseCodeIsOneOfThePersistenceChoices() {
        assertTrue(application.persistenceCodes().contains(PreferencesApplication.DATABASE_PERSISTENCE));
    }

    @Test
    void theSavedPreferencesAreGivenAsCodes() {
        when(service.getSavedPreferences()).thenReturn(new Preferences(Language.IT, PersistenceType.DATABASE));

        assertEquals(new PreferencesInfo("it", "database"), application.savedPreferences());
    }

    @Test
    void theChoicesAreTheCodesOfTheLanguagesAndOfThePersistences() {
        assertEquals(List.of("en", "it"), application.languageCodes());
        assertEquals(List.of("filesystem", "database"), application.persistenceCodes());
    }

    @Test
    void savingValidCodesSavesThePreferences() throws DomainException {
        OperationOutcome outcome = application.savePreferences(new PreferencesInfo("it", "database"));

        assertTrue(outcome.success());
        assertEquals(PreferencesApplicationImpl.PREFERENCES_SAVED_KEY, outcome.messageKey());
        verify(service).save(new Preferences(Language.IT, PersistenceType.DATABASE));
    }

    @Test
    void anUnknownCodeIsRefusedAndNothingIsSaved() throws DomainException {
        OperationOutcome language = application.savePreferences(new PreferencesInfo("fr", "database"));
        OperationOutcome persistence = application.savePreferences(new PreferencesInfo("en", "cloud"));

        assertEquals(PreferencesApplicationImpl.INVALID_PREFERENCE_KEY, language.messageKey());
        assertEquals(List.of("fr"), language.parameters());
        assertEquals(PreferencesApplicationImpl.INVALID_PREFERENCE_KEY, persistence.messageKey());
        assertEquals(List.of("cloud"), persistence.parameters());
        verify(service, never()).save(any());
    }

    @Test
    void aWriteErrorBecomesAnErrorOutcome() throws DomainException {
        doThrow(new DomainException(PreferencesService.SAVE_FAILED_KEY)).when(service).save(Preferences.defaults());

        OperationOutcome outcome = application.savePreferences(new PreferencesInfo("en", "filesystem"));

        assertTrue(outcome.isError());
        assertEquals(PreferencesService.SAVE_FAILED_KEY, outcome.messageKey());
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> new PreferencesApplicationImpl(null));
        assertThrows(NullPointerException.class, () -> application.savePreferences(null));
        assertThrows(NullPointerException.class, () -> new PreferencesInfo(null, "filesystem"));
        assertThrows(NullPointerException.class, () -> new PreferencesInfo("en", null));
    }
}