package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class ShowHelpCommand implements Command {

    private final CommandEventController receiver;
    private final Consumer<List<String>> popup;

    public ShowHelpCommand(CommandEventController receiver, Consumer<List<String>> popup) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.popup = Objects.requireNonNull(popup, "popup must not be null");
    }

    @Override
    public void execute() {
        this.popup.accept(this.receiver.commandSynopses());
    }
}