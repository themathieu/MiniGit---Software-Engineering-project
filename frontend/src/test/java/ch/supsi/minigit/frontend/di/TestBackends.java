package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.BackendModule;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.backend.dataaccess.PreferencesDao;
import com.google.inject.util.Modules;

public final class TestBackends {

    private TestBackends() {
    }

    public static Backend withPreferences(Preferences preferences) {
        PreferencesDao inMemory = new PreferencesDao() {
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
        return new Backend(Modules.override(new BackendModule())
                .with(binder -> binder.bind(PreferencesDao.class).toInstance(inMemory)));
    }

    public static Backend withDefaultPreferences() {
        return withPreferences(Preferences.defaults());
    }
}