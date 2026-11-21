package ch.supsi.minigit.backend.business.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PreferencesTest {

    @Test
    void theDefaultsAreEnglishAndTheFilesystem() {
        Preferences defaults = Preferences.defaults();

        assertEquals(Language.EN, defaults.language());
        assertEquals(PersistenceType.FILESYSTEM, defaults.persistence());
    }

    @Test
    void thePreferencesKeepTheGivenValues() {
        Preferences preferences = new Preferences(Language.IT, PersistenceType.DATABASE);

        assertEquals(Language.IT, preferences.language());
        assertEquals(PersistenceType.DATABASE, preferences.persistence());
    }

    @Test
    void preferencesWithTheSameValuesAreEqual() {
        assertEquals(Preferences.defaults(), new Preferences(Language.EN, PersistenceType.FILESYSTEM));
        assertNotEquals(Preferences.defaults(), new Preferences(Language.IT, PersistenceType.FILESYSTEM));
    }

    @Test
    void theLanguagesAreEnglishAndItalian() {
        assertEquals(List.of(Language.EN, Language.IT), List.of(Language.values()));
    }

    @Test
    void thePersistenceIsTheFilesystemOrTheDatabase() {
        assertEquals(List.of(PersistenceType.FILESYSTEM, PersistenceType.DATABASE), List.of(PersistenceType.values()));
    }

    @Test
    void missingValuesAreRejected() {
        assertThrows(NullPointerException.class, () -> new Preferences(null, PersistenceType.FILESYSTEM));
        assertThrows(NullPointerException.class, () -> new Preferences(Language.EN, null));
    }
}