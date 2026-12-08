package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class DeleteFileCommand implements Command {

    private final FileEventController receiver;
    private final Supplier<Optional<String>> fileNameSupplier;
    private final Predicate<String> confirmation;

    public DeleteFileCommand(FileEventController receiver,
                             Supplier<Optional<String>> fileNameSupplier,
                             Predicate<String> confirmation) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.fileNameSupplier = Objects.requireNonNull(fileNameSupplier, "fileNameSupplier must not be null");
        this.confirmation = Objects.requireNonNull(confirmation, "confirmation must not be null");
    }

    @Override
    public void execute() {
        this.fileNameSupplier.get()
                .filter(this.confirmation)
                .ifPresent(this.receiver::deleteFile);
    }
}
