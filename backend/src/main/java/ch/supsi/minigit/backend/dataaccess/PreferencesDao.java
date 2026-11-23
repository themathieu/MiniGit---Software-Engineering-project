package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.model.Preferences;

import java.io.IOException;

public interface PreferencesDao {

    Preferences load();

    void save(Preferences preferences) throws IOException;
}