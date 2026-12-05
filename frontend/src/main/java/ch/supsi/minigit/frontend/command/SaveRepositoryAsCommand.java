package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

// GUI action 'save repository as' -> asks the location and hands it to the controller
public class SaveRepositoryAsCommand implements Command {

    private final RepositoryEventController receiver;
    private final Supplier<Optional<String>> locationSupplier;

    public SaveRepositoryAsCommand(RepositoryEventController receiver, Supplier<Optional<String>> locationSupplier) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.locationSupplier = Objects.requireNonNull(locationSupplier, "locationSupplier must not be null");
    }

    @Override
    public void execute() {
        this.locationSupplier.get().ifPresent(this.receiver::saveRepositoryAs);
    }
}
