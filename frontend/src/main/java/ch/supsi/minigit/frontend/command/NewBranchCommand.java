package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

// GUI action 'new branch': ask the name and hands it to the controller.
// A cancelled diaglog does nothing; a blank name is passed on, the backend refuses it and the feedback bar shows why.
public class NewBranchCommand implements Command {

    private final RepositoryEventController receiver;
    private final Supplier<Optional<String>> nameSupplier;

    public NewBranchCommand(RepositoryEventController receiver, Supplier<Optional<String>> nameSupplier) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.nameSupplier = Objects.requireNonNull(nameSupplier, "nameSupplier must not be null");
    }

    @Override
    public void execute() {
        this.nameSupplier.get().ifPresent(this.receiver::createBranch);
    }
}
