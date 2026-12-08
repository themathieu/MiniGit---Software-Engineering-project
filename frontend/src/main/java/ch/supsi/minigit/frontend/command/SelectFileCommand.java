package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public class SelectFileCommand implements Command {

    private final FileEventController receiver;
    private final Supplier<Optional<String>> fileNameSupplier;

    public SelectFileCommand(FileEventController receiver, Supplier<Optional<String>> fileNameSupplier) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.fileNameSupplier = Objects.requireNonNull(fileNameSupplier, "fileNameSupplier must not be null");
    }

    @Override
    public void execute() {
        this.fileNameSupplier.get().ifPresent(this.receiver::selectFile);
    }
}