package ch.supsi.minigit.frontend.model.event;

import java.util.*;
import java.util.function.Consumer;

public class ModelEventPublisher implements ModelEventSource {

    private final Map<Class<? extends ModelEvent>, List<Consumer<ModelEvent>>> listeners = new HashMap<>();

    @Override
    public <E extends ModelEvent> void subscribe(Class<E> type, Consumer<? super E> listener) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(listener, "listener must not be null");
        this.listeners.computeIfAbsent(type, key -> new ArrayList<>())
                .add(event -> listener.accept(type.cast(event)));
    }

    // sequential, on the caller's thread: JavaFX noes may be changed only on the FX thread
    public void publish(ModelEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        List.copyOf(this.listeners.getOrDefault(event.getClass(), List.of()))
                .forEach(listener -> listener.accept(event));
    }
}
