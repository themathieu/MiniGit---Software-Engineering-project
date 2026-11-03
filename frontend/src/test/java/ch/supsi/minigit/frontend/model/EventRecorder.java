package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.model.event.ModelEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventSource;

import java.util.ArrayList;
import java.util.List;

// records the events published on a source, so that tests check state, not calls
final class EventRecorder {

    private EventRecorder() {
        // utility class, no instances
    }

    // the events of one type, in publication order
    static <E extends ModelEvent> List<E> record(ModelEventSource source, Class<E> type) {
        List<E> received = new ArrayList<>();
        source.subscribe(type, received::add);
        return received;
    }

    // the events of the given types in one list, to check their relative order
    @SafeVarargs
    static List<ModelEvent> recordInOrder(ModelEventSource source, Class<? extends ModelEvent>... types) {
        List<ModelEvent> received = new ArrayList<>();
        for (Class<? extends ModelEvent> type : types) {
            source.subscribe(type, received::add);
        }
        return received;
    }

    static <E> E last(List<E> events) {
        if (events.isEmpty()) {
            throw new AssertionError("no event was published");
        }
        return events.get(events.size() - 1);
    }
}