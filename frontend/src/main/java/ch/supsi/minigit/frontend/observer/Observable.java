package ch.supsi.minigit.frontend.observer;

import ch.supsi.minigit.frontend.model.event.AbstractEvent;

import java.lang.reflect.Modifier;
import java.util.*;

// Subject of the Observer pattern: maps each concrete event class to the observers registered for exactly that class
public abstract class Observable implements ObserverRegistry {

    private final Map<Class<? extends AbstractEvent>, List<EventObserver<? extends AbstractEvent>>> observers = new HashMap<>();

    @Override
    public <E extends AbstractEvent> void addObserver(EventObserver<? super E> observer, Class<E> eventClass) {
        Objects.requireNonNull(observer, "observer must not be null");
        Objects.requireNonNull(eventClass, "eventClass must not be null");

        // an abstract class or an interface is never the getClass() of an event: the observer would never be notified
        if (eventClass.isInterface() || Modifier.isAbstract(eventClass.getModifiers())) {
            throw new IllegalArgumentException("cannot observer a non-concrete event type: " + eventClass.getName());
        }

        List<EventObserver<? extends AbstractEvent>> registered = this.observers.computeIfAbsent(eventClass, key -> new ArrayList<>());
        if (!registered.contains(observer)) {
            registered.add(observer);
        }
    }

    @Override
    public <E extends AbstractEvent> void removeObserver(EventObserver<? super E> observer, Class<E> eventClass) {
        Objects.requireNonNull(observer, "observer must not be null");
        Objects.requireNonNull(eventClass, "eventClass must not be null");

        List<EventObserver<? extends AbstractEvent>> registered = this.observers.get(eventClass);
        if (registered != null && registered.remove(observer) && registered.isEmpty()) {
            this.observers.remove(eventClass);
        }
    }

    // sequential, on the caller's thread
    @SuppressWarnings("unchecked")
    public <E extends AbstractEvent> void fireEvent(E event) {
        Objects.requireNonNull(event, "event must not be null");

        // a property event whose value did not change is not news for the observers
        if (event.getPropertyName() != null && Objects.equals(event.getOldValue(), event.getNewValue())) {
            return;
        }

        // iterate on a copy: an observer may register another one while it is being notified
        List.copyOf(this.observers.getOrDefault(event.getClass(), List.of())).forEach(observer -> ((EventObserver<E>) observer).onEvent(event));
    }
}
