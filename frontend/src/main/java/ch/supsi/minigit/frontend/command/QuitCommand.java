package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.ExitEventController;

import java.util.Objects;

public class QuitCommand implements Command {

    private final ExitEventController receiver;

    public QuitCommand(ExitEventController receiver) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
    }

    @Override
    public void execute() {
        this.receiver.quit();
    }
}