package ch.supsi.minigit.frontend.model.event;

import java.util.ArrayList;
import java.util.List;

// hand-written test double: records the events published on a source, so that tests check state, not calls
public final class EventRecorder {

    private EventRecorder() {
        // utility class, no instances
    }

    // the events of one type, in publication order
    public static <E extends ModelEvent> List<E> record(ModelEventSource source, Class<E> type) {
        List<E> received = new ArrayList<>();
        source.subscribe(type, received::add);
        return received;
    }

    // the events of the given types in one list, to check their relative order
    @SafeVarargs
    public static List<ModelEvent> recordInOrder(ModelEventSource source, Class<? extends ModelEvent>... types) {
        List<ModelEvent> received = new ArrayList<>();
        for (Class<? extends ModelEvent> type : types) {
            source.subscribe(type, received::add);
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
