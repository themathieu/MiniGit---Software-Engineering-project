package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.model.event.ApplicationQuitEvent;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExitModelTest {

    private final ModelEventPublisher events = new ModelEventPublisher();

    @Test
    void noUnsavedChangesWhenNoSourceHasAny() {
        assertFalse(new ExitModel(List.of(() -> false, () -> false), events).hasUnsavedChanges());
    }

    @Test
    void unsavedChangesWhenAtLeastOneSourceHasSome() {
        assertTrue(new ExitModel(List.of(() -> false, () -> true), events).hasUnsavedChanges());
    }

    @Test
    void noSourcesMeansNoUnsavedChanges() {
        assertFalse(new ExitModel(List.of(), events).hasUnsavedChanges());
    }

    @Test
    void quitAnnouncesTheQuit() {
        List<ApplicationQuitEvent> published = new ArrayList<>();
        events.addObserver(published::add, ApplicationQuitEvent.class);

        new ExitModel(List.of(), events).quit();

        assertEquals(1, published.size());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new ExitModel(null, events));
        assertThrows(NullPointerException.class, () -> new ExitModel(List.of(), null));
    }
}
