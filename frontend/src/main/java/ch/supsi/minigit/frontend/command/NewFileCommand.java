package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public class NewFileCommand implements Command {

    private final FileEventController receiver;
    private final Supplier<Optional<String>> nameSupplier;

    public NewFileCommand(FileEventController receiver, Supplier<Optional<String>> nameSupplier) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.nameSupplier = Objects.requireNonNull(nameSupplier, "nameSupplier must not be null");
    }

    @Override
    public void execute() {
        nameSupplier.get().ifPresent(name -> {
            if (!name.isBlank()) {
                receiver.createNewFile(name);
            }
        });
    }
}
