package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class NewRepositoryCommand implements Command{

    final private RepositoryEventController receiver;
    private String repositoryName;

    public NewRepositoryCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    public void setRepositoryName(String repositoryName) {
        this.repositoryName = repositoryName;
    }

    @Override
    public void execute() {
        if(this.repositoryName != null)
            receiver.createRepository(repositoryName);
    }
}
