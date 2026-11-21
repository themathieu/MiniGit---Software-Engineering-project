package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;

import java.util.Objects;

public class PreferencesModel implements PreferencesEventHandler {

    private final PreferencesApplication preferences;
    private final ModelEventPublisher events;

    public PreferencesModel(PreferencesApplication preferences, ModelEventPublisher events) {
        this.preferences = Objects.requireNonNull(preferences, "preferences must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public PreferencesInfo currentPreferences() {
        return this.preferences.savedPreferences();
    }

    @Override
    public OperationOutcome savePreferences(PreferencesInfo preferences) {
        OperationOutcome outcome = this.preferences.savePreferences(preferences);
        this.events.publish(new OperationCompletedEvent(outcome));
        return outcome;
    }
}