package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.frontend.controller.BuildInfoEventController;

import java.util.Objects;
import java.util.function.Consumer;

public class ShowAboutCommand implements Command {

    private final BuildInfoEventController receiver;
    private final Consumer<ApplicationInfo> popup;

    public ShowAboutCommand(BuildInfoEventController receiver, Consumer<ApplicationInfo> popup) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.popup = Objects.requireNonNull(popup, "popup must not be null");
    }

    @Override
    public void execute() {
        this.popup.accept(this.receiver.applicationInfo());
    }
}
