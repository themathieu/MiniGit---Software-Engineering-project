package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;
import java.util.function.BooleanSupplier;

// menu and toolbar do not know the selected file, so the model deletes the file it shows
// the context menu of the file manager knows the name and uses DeleteFileCommand
public class DeleteCurrentFileCommand implements Command {

    private final FileEventController receiver;
    private final BooleanSupplier confirmation;

    public DeleteCurrentFileCommand(FileEventController receiver, BooleanSupplier confirmation) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.confirmation = Objects.requireNonNull(confirmation, "confirmation must not be null");
    }

    @Override
    public void execute() {
        if (this.confirmation.getAsBoolean()) {
            this.receiver.deleteCurrentFile();
        }
    }
}
