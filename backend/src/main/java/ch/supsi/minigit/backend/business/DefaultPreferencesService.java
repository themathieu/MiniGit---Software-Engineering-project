package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.backend.dataaccess.PreferencesDao;

import java.io.IOException;
import java.util.Objects;

public class DefaultPreferencesService implements PreferencesService {

    private final PreferencesDao dao;
    private final Preferences preferences;
    private Preferences savedPreferences;

    public DefaultPreferencesService(PreferencesDao dao) {
        this.dao = Objects.requireNonNull(dao, "dao cannot be null");
        this.preferences = dao.load();
        this.savedPreferences = this.preferences;
    }

    @Override
    public Preferences getPreferences() {
        return preferences;
    }

    @Override
    public Preferences getSavedPreferences() {
        return savedPreferences;
    }

    @Override
    public void save(Preferences preferences) throws DomainException {
        Objects.requireNonNull(preferences, "preferences cannot be null");
        try {
            dao.save(preferences);
        } catch (IOException e) {
            throw new DomainException(SAVE_FAILED_KEY);
        }
        this.savedPreferences = preferences;
    }
}