package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.backend.dataaccess.PreferencesDao;

import java.util.Objects;

public class DefaultPreferencesService implements PreferencesService {

    private final Preferences preferences;

    public DefaultPreferencesService(PreferencesDao dao) {
        this.preferences = Objects.requireNonNull(dao, "dao cannot be null").load();
    }

    @Override
    public Preferences getPreferences() {
        return preferences;
    }
}