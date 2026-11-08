package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public class ResetFileCommand implements Command {

    private final FileEventController receiver;
    private final BooleanSupplier confirmation;

    public ResetFileCommand(FileEventController receiver, BooleanSupplier confirmation) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.confirmation = Objects.requireNonNull(confirmation, "confirmation must not be null");
    }

    @Override
    public void execute() {
        if (this.confirmation.getAsBoolean()) {
            this.receiver.resetFile();
        }
    }
}
