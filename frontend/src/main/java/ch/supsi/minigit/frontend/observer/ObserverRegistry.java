package ch.supsi.minigit.frontend.observer;

import ch.supsi.minigit.frontend.model.event.AbstractEvent;

public interface ObserverRegistry {

    <E extends AbstractEvent> void addObserver(EventObserver<? super E> observer, Class<E> eventClass);

    // keep the reference of the observer you registered
    <E extends AbstractEvent> void removeObserver(EventObserver<? super E> observer, Class<E> eventClass);
}
