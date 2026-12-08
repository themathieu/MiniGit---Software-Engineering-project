package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.frontend.model.event.ApplicationQuitEvent;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import java.util.List;
import java.util.Objects;

public class ExitModel implements ExitHandler {

    private final List<UnsavedChanges> sources;
    private final ModelEventPublisher events;

    public ExitModel(List<UnsavedChanges> sources, ModelEventPublisher events) {
        this.sources = List.copyOf(Objects.requireNonNull(sources, "sources cannot be null"));
        this.events = Objects.requireNonNull(events, "events cannot be null");
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.sources.stream().anyMatch(UnsavedChanges::hasUnsavedChanges);
    }

    @Override
    public void quit() {
        this.events.fireEvent(new ApplicationQuitEvent(this));
    }
}