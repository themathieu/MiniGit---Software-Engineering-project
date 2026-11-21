package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PreferencesInfo;

public interface PreferencesEventHandler extends EventHandler {

    PreferencesInfo currentPreferences();

    OperationOutcome savePreferences(PreferencesInfo preferences);
}