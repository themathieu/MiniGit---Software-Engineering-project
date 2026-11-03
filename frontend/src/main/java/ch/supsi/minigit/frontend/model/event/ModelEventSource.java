package ch.supsi.minigit.frontend.model.event;

import java.util.function.Consumer;

public interface ModelEventSource {

    // Subject side of the Observer, as seen by the observers (views, CLI printer)
    // they can only subscribe, never publish
    <E extends ModelEvent> void subscribe(Class<E> type, Consumer<? super E> listener);
}
