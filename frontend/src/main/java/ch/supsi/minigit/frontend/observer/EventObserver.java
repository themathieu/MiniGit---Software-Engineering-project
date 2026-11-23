package ch.supsi.minigit.frontend.observer;

import ch.supsi.minigit.frontend.model.event.AbstractEvent;

// Observer side of the pattern: reacts to the events of the subject
@FunctionalInterface
public interface EventObserver<E extends AbstractEvent> {
    void onEvent(E event);
}
