package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.PreferencesInfo;

public interface PreferencesEventHandler extends EventHandler {

    PreferencesInfo currentPreferences();

    void savePreferences(PreferencesInfo preferences);
}