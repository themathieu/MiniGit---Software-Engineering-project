package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;


public class EditFileCommand implements Command {

    private final FileEventController receiver;

    public EditFileCommand(FileEventController receiver) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
    }

    @Override
    public void execute() {
        this.receiver.editFile();
    }
}