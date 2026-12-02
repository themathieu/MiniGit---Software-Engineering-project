package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.backend.business.model.BuildInfo;
import ch.supsi.minigit.frontend.controller.BuildInfoEventController;

import java.util.Objects;
import java.util.function.BiConsumer;

public class ShowAboutCommand implements Command {

    private final BuildInfoEventController receiver;
    private final BiConsumer<BuildInfo, BuildInfo> popup;

    public ShowAboutCommand(BuildInfoEventController receiver, BiConsumer<BuildInfo, BuildInfo> popup) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.popup = Objects.requireNonNull(popup, "popup must not be null");
    }

    @Override
    public void execute() {
        this.popup.accept(this.receiver.clientBuildInfo(), this.receiver.backendBuildInfo());
    }
}
