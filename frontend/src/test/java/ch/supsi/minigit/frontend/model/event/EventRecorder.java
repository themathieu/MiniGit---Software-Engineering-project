package ch.supsi.minigit.frontend.model.event;

import ch.supsi.minigit.frontend.observer.ObserverRegistry;

import java.util.ArrayList;
import java.util.List;

// hand-written test double: records the events published on a source, so that tests check state, not calls
public final class EventRecorder {

    // source of the events a test builds by hand: it is never compared (see equals of the events)
    public static final Object SOURCE = new Object();

    private EventRecorder() {
        // utility class, no instances
    }

    // the events of one type, in publication order
    public static <E extends AbstractEvent> List<E> record(ObserverRegistry source, Class<E> type) {
        List<E> received = new ArrayList<>();
        source.addObserver(received::add, type);
        return received;
    }

    // the events of the given types in one list, to check their relative order
    @SafeVarargs
    public static List<AbstractEvent> recordInOrder(ObserverRegistry source, Class<? extends AbstractEvent>... types) {
        List<AbstractEvent> received = new ArrayList<>();
        for (Class<? extends AbstractEvent> type : types) {
            source.addObserver(received::add, type);
        }
        return received;
    }

    public static <E> E last(List<E> events) {
        if (events.isEmpty()) {
            throw new AssertionError("no event was published");
        }
        return events.get(events.size() - 1);
    }
}
