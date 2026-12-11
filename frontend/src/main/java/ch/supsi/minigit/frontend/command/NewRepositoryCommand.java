package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class NewRepositoryCommand implements Command {

    final private RepositoryEventController receiver;

    public NewRepositoryCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.createRepository();
    }
}
