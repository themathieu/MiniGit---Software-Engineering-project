package ch.supsi.minigit.frontend.model.event;

import org.junit.jupiter.api.Test;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;
import static org.junit.jupiter.api.Assertions.*;

class AbstractEventTest {

    private static final class NotificationEvent extends AbstractEvent {
        NotificationEvent(Object source) {
            super(source);
        }
    }

    private static final class PropertyEvent extends AbstractEvent {
        PropertyEvent(Object source) {
            super(source, "name", "old", "new");
        }
    }

    @Test
    void aNotificationEventHasASourceAndNoProperty() {
        NotificationEvent event = new NotificationEvent(SOURCE);

        assertSame(SOURCE, event.getSource());
        assertNull(event.getPropertyName());
        assertNull(event.getOldValue());
        assertNull(event.getNewValue());
    }

    @Test
    void aPropertyEventCarriesTheNameAndTheOldAndNewValues() {
        PropertyEvent event = new PropertyEvent(SOURCE);

        assertSame(SOURCE, event.getSource());
        assertEquals("name", event.getPropertyName());
        assertEquals("old", event.getOldValue());
        assertEquals("new", event.getNewValue());
    }

    @Test
    void anEventWithoutASourceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new NotificationEvent(null));
    }
}
