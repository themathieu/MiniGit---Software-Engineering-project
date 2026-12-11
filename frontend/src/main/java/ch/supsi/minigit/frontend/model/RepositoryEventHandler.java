package ch.supsi.minigit.frontend.model;


public interface RepositoryEventHandler extends EventHandler {
    void createRepository();

    void createBranch(String branchName);

    void saveRepository();

    void saveRepositoryAs(String location);

    void openRepository(String location);

    boolean hasSaveLocation();

}
