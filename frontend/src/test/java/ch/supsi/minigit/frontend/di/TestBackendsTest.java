package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.application.PreferencesInfo;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestBackendsTest {

    @Test
    void theSavedPreferencesStayInsideTheirBackend() {
        Backend backend = TestBackends.withDefaultPreferences();
        String persistence = backend.preferences().persistenceCodes().get(0);

        assertTrue(backend.preferences().savePreferences(new PreferencesInfo("it", persistence)).success());

        assertEquals("it", backend.preferences().savedPreferences().languageCode());
        assertEquals("en", TestBackends.withDefaultPreferences().preferences().savedPreferences().languageCode());
    }

    @Test
    void aRepositoryIsSavedInTheStoreOfTheBackend() {
        Backend backend = TestBackends.withDefaultPreferences();
        backend.miniGit().createRepository();

        assertTrue(backend.persistence().saveRepositoryAs("walkthrough").success());

        assertEquals(Optional.of("walkthrough"), backend.persistence().currentRepositoryLocation());
    }
}