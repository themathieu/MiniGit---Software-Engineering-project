package ch.supsi.minigit.backend;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.backend.business.PreferencesDao;
import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.backend.dataaccess.db.DatabaseRepositoryStore;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.filesystem.FileSystemRepositoryStore;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.util.Modules;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// the choice of the repository store from the persistence preference; the database is the in-memory H2 of the tests
class BackendModuleTest {

    private static final Preferences FILESYSTEM = new Preferences(Language.EN, PersistenceType.FILESYSTEM);
    private static final Preferences DATABASE = new Preferences(Language.EN, PersistenceType.DATABASE);

    private final List<JpaManager> managers = new ArrayList<>();

    @AfterEach
    void closeTheDatabases() {
        managers.forEach(JpaManager::close);
    }

    // fake of the preferences file
    private static PreferencesDao preferencesFile(Preferences preferences) {
        return new PreferencesDao() {
            private Preferences current = preferences;

            @Override
            public Preferences load() {
                return current;
            }

            @Override
            public void save(Preferences saved) {
                current = saved;
            }
        };
    }

    // the production module with the preferences file and the persistence unit replaced
    private Module backendModule(Preferences preferences, String persistenceUnit) {
        JpaManager jpa = new JpaManager(persistenceUnit);
        managers.add(jpa);
        return Modules.override(new BackendModule()).with(binder -> {
            binder.bind(PreferencesDao.class).toInstance(preferencesFile(preferences));
            binder.bind(JpaManager.class).toInstance(jpa);
        });
    }

    private Class<?> storeClassFor(Preferences preferences) {
        Injector injector = Guice.createInjector(backendModule(preferences, "minigit-test-pu"));
        return injector.getInstance(RepositoryStore.class).getClass();
    }

    @Test
    void theFilesystemPreferenceSelectsTheFilesystemStore() {
        assertEquals(FileSystemRepositoryStore.class, storeClassFor(FILESYSTEM));
    }

    @Test
    void theDatabasePreferenceSelectsTheDatabaseStore() {
        assertEquals(DatabaseRepositoryStore.class, storeClassFor(DATABASE));
    }

    @Test
    void aSavedPreferenceChangesTheStoreOnlyAtTheNextStart() {
        Injector injector = Guice.createInjector(backendModule(FILESYSTEM, "minigit-test-pu"));

        OperationOutcome saved = injector.getInstance(PreferencesApplication.class)
                .savePreferences(new PreferencesInfo("en", "database"));

        assertTrue(saved.success());

        // the store is created after the save, but from the preferences in use (cold reload)
        assertEquals(FileSystemRepositoryStore.class, injector.getInstance(RepositoryStore.class).getClass());
    }

    @Test
    void withTheDatabasePreferenceTheRepositoryIsSavedInTheDatabase() {
        Backend backend = new Backend(backendModule(DATABASE, "minigit-test-pu"));
        backend.miniGit().createRepository();

        OperationOutcome first = backend.persistence().saveRepositoryAs("project");
        backend.miniGit().createRepository();
        OperationOutcome second = backend.persistence().saveRepositoryAs("project");

        assertTrue(first.success());
        assertFalse(second.success());
        assertEquals("error.repository.exists", second.messageKey());
        assertEquals(List.of("project"), second.parameters());
    }

    @Test
    void withTheDatabasePreferenceTheBackendStartsEvenWithoutTheDatabase() {
        // an unknown unit stands for PostgreSQL not running
        Backend backend = assertDoesNotThrow(() -> new Backend(backendModule(DATABASE, "no-such-pu")));
        backend.miniGit().createRepository();

        OperationOutcome outcome = backend.persistence().saveRepositoryAs("project");

        assertFalse(outcome.success());
        assertEquals(RepositoryStore.STORE_FAILED_KEY, outcome.messageKey());
        assertEquals(List.of("project"), outcome.parameters());
    }

    @Test
    void withTheDatabasePreferenceTheFacadeSaysWhetherTheDatabaseIsAvailable() {
        Backend running = new Backend(backendModule(DATABASE, "minigit-test-pu"));
        Backend notRunning = new Backend(backendModule(DATABASE, "no-such-pu"));

        OperationOutcome available = running.persistence().checkPersistence();
        OperationOutcome unavailable = notRunning.persistence().checkPersistence();

        assertEquals(OperationOutcome.success("persistence.available"), available);
        assertEquals(OperationOutcome.error(DatabaseRepositoryStore.UNAVAILABLE_KEY), unavailable);
    }
}
