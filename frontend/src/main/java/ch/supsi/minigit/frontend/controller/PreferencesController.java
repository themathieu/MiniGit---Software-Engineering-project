package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.frontend.model.PreferencesEventHandler;

import java.util.Objects;

public class PreferencesController implements PreferencesEventController {

    private final PreferencesEventHandler preferencesModel;

    public PreferencesController(PreferencesEventHandler preferencesModel) {
        this.preferencesModel = Objects.requireNonNull(preferencesModel, "preferencesModel must not be null");
    }

    @Override
    public PreferencesInfo currentPreferences() {
        return this.preferencesModel.currentPreferences();
    }

    @Override
    public void savePreferences(PreferencesInfo preferences) {
        this.preferencesModel.savePreferences(preferences);
    }
}