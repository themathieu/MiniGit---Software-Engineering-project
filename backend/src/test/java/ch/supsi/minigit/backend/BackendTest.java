package ch.supsi.minigit.backend;

import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.backend.dataaccess.PreferencesDao;
import com.google.inject.util.Modules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BackendTest {

    // fake of the preferences file
    private static final PreferencesDao IN_MEMORY_PREFERENCES = new PreferencesDao() {
        @Override
        public Preferences load() {
            return Preferences.defaults();
        }

        @Override
        public void save(Preferences preferences) {
        }
    };

    private final Backend backend = new Backend(Modules.override(new BackendModule())
            .with(binder -> binder.bind(PreferencesDao.class).toInstance(IN_MEMORY_PREFERENCES)));

    @Test
    void theFacadesAreSingletons() {
        assertSame(backend.miniGit(), backend.miniGit());
        assertSame(backend.commands(), backend.commands());
        assertSame(backend.preferences(), backend.preferences());
        assertSame(backend.persistence(), backend.persistence());
    }

    @Test
    void theCommandsWorkOnTheRepositoryOfTheFacade() {
        backend.miniGit().createRepository();
        backend.commands().execute("touch a.txt");

        assertEquals("a.txt", backend.miniGit().listFiles().files().get(0).name());
    }

    @Test
    void thePreferencesComeFromTheBoundDao() {
        assertEquals("en", backend.preferences().languageCode());
    }

    @Test
    void twoBackendsAreIndependent() {
        Backend other = new Backend(Modules.override(new BackendModule())
                .with(binder -> binder.bind(PreferencesDao.class).toInstance(IN_MEMORY_PREFERENCES)));

        backend.miniGit().createRepository();

        assertFalse(other.miniGit().hasActiveRepository());
    }
}