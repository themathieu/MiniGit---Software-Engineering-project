package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public class EditContentCommand implements Command {

    private final FileEventController receiver;
    private final Supplier<Optional<String>> contentSupplier;

    public EditContentCommand(FileEventController receiver, Supplier<Optional<String>> contentSupplier) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.contentSupplier = Objects.requireNonNull(contentSupplier, "contentSupplier must not be null");
    }

    @Override
    public void execute() {
        this.contentSupplier.get().ifPresent(this.receiver::editContent);
    }
}