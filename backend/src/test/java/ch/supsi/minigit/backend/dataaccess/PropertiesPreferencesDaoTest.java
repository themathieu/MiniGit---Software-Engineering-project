package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PropertiesPreferencesDaoTest {

    @TempDir
    Path folder;

    private Path file() {
        return folder.resolve("preferences.properties");
    }

    private Preferences loadFrom(String content) throws IOException {
        Files.writeString(file(), content, StandardCharsets.UTF_8);
        return new PropertiesPreferencesDao(file()).load();
    }

    @Test
    void withoutAFileTheDefaultsAreLoaded() {
        assertEquals(Preferences.defaults(), new PropertiesPreferencesDao(file()).load());
    }

    @Test
    void theSavedPreferencesAreLoadedBack() throws IOException {
        Preferences preferences = new Preferences(Language.IT, PersistenceType.DATABASE);
        new PropertiesPreferencesDao(file()).save(preferences);

        assertEquals(preferences, new PropertiesPreferencesDao(file()).load());
    }

    @Test
    void theSavedFileIsHumanReadable() throws IOException {
        new PropertiesPreferencesDao(file()).save(new Preferences(Language.IT, PersistenceType.DATABASE));

        String content = Files.readString(file(), StandardCharsets.UTF_8);
        assertTrue(content.contains("language=it"), content);
        assertTrue(content.contains("persistence=database"), content);
    }

    @Test
    void savingCreatesTheMissingFolders() throws IOException {
        Path nested = folder.resolve(".minigit").resolve("preferences.properties");

        new PropertiesPreferencesDao(nested).save(Preferences.defaults());

        assertTrue(Files.exists(nested));
    }

    @Test
    void anInvalidValueFallsBackToItsDefault() throws IOException {
        assertEquals(new Preferences(Preferences.DEFAULT_LANGUAGE, PersistenceType.DATABASE),
                loadFrom("language=fr\npersistence=database\n"));
        assertEquals(new Preferences(Language.IT, Preferences.DEFAULT_PERSISTENCE),
                loadFrom("language=it\npersistence=cloud\n"));
    }

    @Test
    void aMissingValueFallsBackToItsDefault() throws IOException {
        assertEquals(new Preferences(Language.IT, Preferences.DEFAULT_PERSISTENCE), loadFrom("language=it\n"));
        assertEquals(Preferences.defaults(), loadFrom(""));
    }

    @Test
    void caseAndSpacesOfTheValuesDoNotMatter() throws IOException {
        assertEquals(new Preferences(Language.IT, PersistenceType.DATABASE),
                loadFrom("language =  IT \npersistence= Database\n"));
    }

    @Test
    void aMalformedFileGivesTheDefaults() throws IOException {
        assertEquals(Preferences.defaults(), loadFrom("language=\\uZZZZ\n"));
    }

    @Test
    void anUnreadableFileGivesTheDefaults() throws IOException {
        Files.createDirectory(file());

        assertEquals(Preferences.defaults(), new PropertiesPreferencesDao(file()).load());
    }

    @Test
    void theDefaultFileIsInTheUserHome() {
        Path file = new PropertiesPreferencesDao().file();

        assertEquals(PropertiesPreferencesDao.defaultFile(), file);
        assertTrue(file.startsWith(Path.of(System.getProperty("user.home"))));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> new PropertiesPreferencesDao(null));
        assertThrows(NullPointerException.class, () -> new PropertiesPreferencesDao(file()).save(null));
    }
}