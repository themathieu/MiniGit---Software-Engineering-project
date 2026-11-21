package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.backend.application.PreferencesInfo;

public interface PreferencesEventController extends EventController {

    PreferencesInfo currentPreferences();

    void savePreferences(PreferencesInfo preferences);
}