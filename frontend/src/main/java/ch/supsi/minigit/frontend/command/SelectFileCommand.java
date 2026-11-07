package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;


public class SelectFileCommand implements Command {

    private final FileEventController receiver;
    private String fileName;

    public SelectFileCommand(FileEventController receiver) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public void execute() {
        if (this.fileName != null) {
            this.receiver.selectFile(this.fileName);
        }
    }
}