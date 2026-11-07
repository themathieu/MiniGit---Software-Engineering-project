package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.function.Predicate;

public class DeleteFileCommand implements Command {

    private final FileEventController receiver;
    private final Predicate<String> confirmation; // dialog
    private String fileName;

    public DeleteFileCommand(FileEventController receiver, Predicate<String> confirmation) {
        this.receiver = receiver;
        this.confirmation = confirmation;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public void execute() {
        if (this.fileName != null && this.confirmation.test(this.fileName)) {
            this.receiver.deleteFile(this.fileName);
        }
    }
}
