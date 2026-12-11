package ch.supsi.minigit.frontend.observer;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.AbstractEvent;
import ch.supsi.minigit.frontend.model.event.EditorState;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;
import static org.junit.jupiter.api.Assertions.*;

class ObservableTest {

    private static final RepositoryChangedEvent REPOSITORY_CREATED = new RepositoryChangedEvent(SOURCE, true, "main");

    private abstract static class AbstractTestEvent extends AbstractEvent {
        AbstractTestEvent(Object source) {
            super(source);
        }
    }

    // property event of the test: the name "counter" with its old and new values
    private static final class CounterEvent extends AbstractEvent {
        CounterEvent(Object source, int oldValue, int newValue) {
            super(source, "counter", oldValue, newValue);
        }
    }

    private final Observable subject = new Observable() {
    };

    @Test
    void anObserverReceivesTheEventsOfItsType() {
        List<RepositoryChangedEvent> received = new ArrayList<>();
        subject.addObserver(received::add, RepositoryChangedEvent.class);

        subject.fireEvent(REPOSITORY_CREATED);

        assertEquals(List.of(REPOSITORY_CREATED), received);
    }

    @Test
    void anObserverDoesNotReceiveEventsOfAnotherType() {
        List<RepositoryChangedEvent> received = new ArrayList<>();
        subject.addObserver(received::add, RepositoryChangedEvent.class);

        subject.fireEvent(new FilesChangedEvent(SOURCE, List.of("a.txt")));

        assertTrue(received.isEmpty());
    }

    @Test
    void allTheObserversOfATypeAreNotifiedInRegistrationOrder() {
        List<String> calls = new ArrayList<>();
        subject.addObserver(event -> calls.add("first"), RepositoryChangedEvent.class);
        subject.addObserver(event -> calls.add("second"), RepositoryChangedEvent.class);

        subject.fireEvent(REPOSITORY_CREATED);

        assertEquals(List.of("first", "second"), calls);
    }

    @Test
    void firingWithoutObserversDoesNothing() {
        assertDoesNotThrow(() -> subject.fireEvent(new OperationCompletedEvent(SOURCE, OperationOutcome.success("repository.created"))));
    }

    @Test
    void anObserverRegisteredWhileFiringIsNotifiedFromTheNextEvent() {
        List<String> calls = new ArrayList<>();
        subject.addObserver(
                event -> subject.addObserver(later -> calls.add("late"), RepositoryChangedEvent.class),
                RepositoryChangedEvent.class);

        subject.fireEvent(REPOSITORY_CREATED);
        assertTrue(calls.isEmpty());

        subject.fireEvent(REPOSITORY_CREATED);
        assertEquals(List.of("late"), calls);
    }

    @Test
    void theSameObserverIsRegisteredOnlyOnceForAType() {
        List<RepositoryChangedEvent> received = new ArrayList<>();
        EventObserver<RepositoryChangedEvent> observer = received::add;
        subject.addObserver(observer, RepositoryChangedEvent.class);
        subject.addObserver(observer, RepositoryChangedEvent.class);

        subject.fireEvent(REPOSITORY_CREATED);

        assertEquals(1, received.size());
    }

    @Test
    void aRemovedObserverIsNotNotifiedAnymore() {
        List<RepositoryChangedEvent> received = new ArrayList<>();
        EventObserver<RepositoryChangedEvent> observer = received::add;
        subject.addObserver(observer, RepositoryChangedEvent.class);

        subject.removeObserver(observer, RepositoryChangedEvent.class);
        subject.fireEvent(REPOSITORY_CREATED);

        assertTrue(received.isEmpty());
    }

    @Test
    void removingAnObserverThatWasNeverRegisteredDoesNothing() {
        EventObserver<RepositoryChangedEvent> observer = event -> {
        };

        assertDoesNotThrow(() -> subject.removeObserver(observer, RepositoryChangedEvent.class));
    }

    @Test
    void aPropertyEventWithAChangedValueIsDelivered() {
        List<CounterEvent> received = new ArrayList<>();
        subject.addObserver(received::add, CounterEvent.class);

        subject.fireEvent(new CounterEvent(SOURCE, 0, 1));

        assertEquals(1, received.size());
        assertEquals(1, received.get(0).getNewValue());
    }

    @Test
    void aPropertyEventWhoseValueDidNotChangeIsDropped() {
        List<CounterEvent> received = new ArrayList<>();
        subject.addObserver(received::add, CounterEvent.class);

        subject.fireEvent(new CounterEvent(SOURCE, 1, 1));

        assertTrue(received.isEmpty());
    }

    @Test
    void aNotificationEventIsAlwaysDeliveredEvenIfRepeated() {
        List<RepositoryChangedEvent> received = new ArrayList<>();
        subject.addObserver(received::add, RepositoryChangedEvent.class);

        subject.fireEvent(REPOSITORY_CREATED);
        subject.fireEvent(REPOSITORY_CREATED);

        assertEquals(2, received.size());
    }

    @Test
    void aPropertyEventWithoutAPreviousValueIsDelivered() {
        List<EditorStateChangedEvent> received = new ArrayList<>();
        subject.addObserver(received::add, EditorStateChangedEvent.class);

        subject.fireEvent(new EditorStateChangedEvent(SOURCE, null, new EditorState("", false, false)));

        assertEquals(1, received.size());
    }

    @Test
    void anObserverCannotBeRegisteredOnANonConcreteEventType() {
        assertThrows(IllegalArgumentException.class, () -> subject.addObserver(event -> {
        }, AbstractEvent.class));
        assertThrows(IllegalArgumentException.class, () -> subject.addObserver(event -> {
        }, AbstractTestEvent.class));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> subject.addObserver(null, RepositoryChangedEvent.class));
        assertThrows(NullPointerException.class, () -> subject.addObserver(event -> {
        }, null));
        assertThrows(NullPointerException.class, () -> subject.removeObserver(null, RepositoryChangedEvent.class));
        assertThrows(NullPointerException.class, () -> subject.fireEvent(null));
    }
}
