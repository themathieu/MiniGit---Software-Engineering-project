package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;

// "save file" action: saves the content of the editor (the model knows the current file and its unsaved text)
public class SaveFileCommand implements Command {

    private final FileEventController receiver;

    public SaveFileCommand(FileEventController receiver) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
    }

    @Override
    public void execute() {
        this.receiver.saveFile();
    }
}
