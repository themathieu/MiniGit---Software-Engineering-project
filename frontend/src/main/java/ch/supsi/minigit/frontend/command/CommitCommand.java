package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.VersionControlEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

// GUI action "commit" ask the message and the files through an injected supplier
// then asks the controller to commit them. Nothing happens if the user cancels the dialog
public class CommitCommand implements Command {

    private final VersionControlEventController receiver;
    private final Supplier<Optional<CommitRequest>> requestSupplier;

    public CommitCommand(VersionControlEventController receiver, Supplier<Optional<CommitRequest>> requestSupplier) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.requestSupplier = Objects.requireNonNull(requestSupplier, "requestSupplier must not be null");
    }

    @Override
    public void execute() {
        this.requestSupplier.get().ifPresent(request -> this.receiver.commit(request.message(), request.fileNames()));
    }
}
