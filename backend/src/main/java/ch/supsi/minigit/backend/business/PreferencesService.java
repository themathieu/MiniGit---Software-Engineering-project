package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Preferences;

public interface PreferencesService {

    String SAVE_FAILED_KEY = "error.preferences.save";

    Preferences getPreferences();

    Preferences getSavedPreferences();

    void save (Preferences preferences) throws DomainException;
}