package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;
import java.util.function.BooleanSupplier;

// "Delete file" action of the menu and the toolbar: they do not know the selected file, so the model deletes its current file
// after the confirmation (dialog built in MainFx). The context menu of the file manager uses DeleteFileCommand, which knows the name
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
