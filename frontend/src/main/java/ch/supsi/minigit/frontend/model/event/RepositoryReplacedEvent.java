package ch.supsi.minigit.frontend.model.event;

public class RepositoryReplacedEvent extends AbstractEvent{

    public RepositoryReplacedEvent(Object source) {
        super(source);
    }

    @Override
    public String toString() {
        return "RepositoryReplacedEvent";
    }
}
