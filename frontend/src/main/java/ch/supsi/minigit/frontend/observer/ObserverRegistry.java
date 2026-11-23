package ch.supsi.minigit.frontend.observer;

import ch.supsi.minigit.frontend.model.event.AbstractEvent;

// the side of the Subject seen by the observes (views): they can register and unregister
public interface ObserverRegistry {

    // the observer is notified on the events whose class is exactly eventCalss
    <E extends AbstractEvent> void addObserver(EventObserver<? super E> observer, Class<E> eventClass);

    // keep the reference of the observer you registered: a new lambda is not equal to the old one
    <E extends AbstractEvent> void removeObserver(EventObserver<? super E> observer, Class<E> eventClass);
}
