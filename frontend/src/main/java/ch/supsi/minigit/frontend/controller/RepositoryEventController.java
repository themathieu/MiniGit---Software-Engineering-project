package ch.supsi.minigit.frontend.controller;

public interface RepositoryEventController extends EventController{

    void createRepository();
    void createBranch(String branchName);
}
