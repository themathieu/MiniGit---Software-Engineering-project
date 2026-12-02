package ch.supsi.minigit.frontend.model.event;

public final class ApplicationQuitEvent extends AbstractEvent {

    public ApplicationQuitEvent(Object source) {
        super(source);
    }

    @Override
    public String toString() {
        return "ApplicationQuitEvent";
    }
}