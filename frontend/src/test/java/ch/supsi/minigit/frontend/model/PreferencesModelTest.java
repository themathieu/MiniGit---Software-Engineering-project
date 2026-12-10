package ch.supsi.minigit.frontend.model;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.last;
import static ch.supsi.minigit.frontend.model.event.EventRecorder.record;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreferencesModelTest {

    private final PreferencesApplication application = mock(PreferencesApplication.class);
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final PreferencesModel model = new PreferencesModel(application, events);

    @Test
    void theCurrentPreferencesAreTheSavedOnes() {
        PreferencesInfo saved = new PreferencesInfo("it", "database");
        when(application.savedPreferences()).thenReturn(saved);

        assertEquals(saved, model.currentPreferences());
    }

    @Test
    void savingPublishesTheOutcome() {
        PreferencesInfo chosen = new PreferencesInfo("it", "filesystem");
        OperationOutcome saved = OperationOutcome.success("preferences.saved");
        when(application.savePreferences(chosen)).thenReturn(saved);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.savePreferences(chosen));

        assertSame(saved, outcome);
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, saved)), outcomes);
    }

    @Test
    void anErrorIsPublishedToo() {
        PreferencesInfo chosen = new PreferencesInfo("en", "filesystem");
        OperationOutcome error = OperationOutcome.error("error.preferences.save");
        when(application.savePreferences(chosen)).thenReturn(error);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        model.savePreferences(chosen);

        assertEquals(List.of(new OperationCompletedEvent(SOURCE, error)), outcomes);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new PreferencesModel(null, events));
        assertThrows(NullPointerException.class, () -> new PreferencesModel(application, null));
    }

    private OperationOutcome outcomeOf(Runnable action) {
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        action.run();
        return last(outcomes).outcome();
    }
}
