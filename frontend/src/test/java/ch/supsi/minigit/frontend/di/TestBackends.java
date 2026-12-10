package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.BackendModule;
import ch.supsi.minigit.backend.business.PreferencesDao;
import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.backend.business.model.Repository;
import com.google.inject.util.Modules;

import java.util.HashMap;
import java.util.Map;

public final class TestBackends {

    private TestBackends() {
    }

    public static Backend withPreferences(Preferences preferences) {
        PreferencesDao inMemoryPreferences = new PreferencesDao() {
            private Preferences current = preferences;

            @Override
            public Preferences load() {
                return this.current;
            }

            @Override
            public void save(Preferences saved) {
                this.current = saved;
            }
        };

        RepositoryStore inMemoryStore = new RepositoryStore() {
            private final Map<String, Repository> saved = new HashMap<>();

            @Override
            public void save(Repository repository, String location) {
                this.saved.put(location, repository);
            }

            @Override
            public Repository load(String location) throws DomainException {
                Repository repository = this.saved.get(location);
                if (repository == null) {
                    throw new DomainException(NOT_FOUND_KEY, location);
                }
                return repository;
            }

            @Override
            public boolean exists(String location) {
                return this.saved.containsKey(location);
            }

            @Override
            public void checkAvailable() {
            }
        };

        return new Backend(Modules.override(new BackendModule()).with(binder -> {
            binder.bind(PreferencesDao.class).toInstance(inMemoryPreferences);
            binder.bind(RepositoryStore.class).toInstance(inMemoryStore);
        }));
    }

    public static Backend withDefaultPreferences() {
        return withPreferences(Preferences.defaults());
    }
}