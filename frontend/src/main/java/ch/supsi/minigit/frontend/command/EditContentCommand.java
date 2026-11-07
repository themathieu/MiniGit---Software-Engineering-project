package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

import java.util.Objects;

public class EditContentCommand implements Command {

    private final FileEventController receiver;
    private String content;

    public EditContentCommand(FileEventController receiver) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public void execute() {
        if (this.content != null) {
            this.receiver.editContent(this.content);
        }
    }
}