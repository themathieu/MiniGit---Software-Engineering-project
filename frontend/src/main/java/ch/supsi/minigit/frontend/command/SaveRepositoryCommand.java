package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

import java.util.Objects;

// GUI action 'save repository' -> saves again where the whole repository was saved
public class SaveRepositoryCommand implements Command {

    private final RepositoryEventController receiver;
    private final Command saveAs;

    public SaveRepositoryCommand(RepositoryEventController receiver, Command saveAs) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.saveAs = Objects.requireNonNull(saveAs, "saveAs must not be null");
    }

    @Override
    public void execute() {
        if (this.receiver.hasSaveLocation()) {
            this.receiver.saveRepository();
        } else {
            this.saveAs.execute();
        }
    }

}
