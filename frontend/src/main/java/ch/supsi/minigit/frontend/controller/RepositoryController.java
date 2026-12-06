package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;

// knows only the model handler: the views are refreshed by the events the model publishes
public class RepositoryController implements RepositoryEventController {

    private final RepositoryEventHandler repositoryModel;

    public RepositoryController(RepositoryEventHandler repositoryModel) {
        this.repositoryModel = repositoryModel;
    }

    @Override
    public void createRepository() {
        this.repositoryModel.createRepository();
    }

    @Override
    public void createBranch(String branchName) {
        this.repositoryModel.createBranch(branchName);
    }

    @Override
    public void saveRepository() {
        this.repositoryModel.saveRepository();
    }

    @Override
    public void saveRepositoryAs(String location) {
        this.repositoryModel.saveRepositoryAs(location);
    }

    @Override
    public void openRepository(String location) {
        this.repositoryModel.openRepository(location);
    }

    @Override
    public boolean hasSaveLocation() {
        return this.repositoryModel.hasSaveLocation();
    }

}