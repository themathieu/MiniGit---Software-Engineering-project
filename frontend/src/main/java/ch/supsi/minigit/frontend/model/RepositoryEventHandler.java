package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;

public interface RepositoryEventHandler extends EventHandler{
    OperationOutcome createRepository();

    OperationOutcome createBranch(String branchName);

    OperationOutcome saveRepository();

    OperationOutcome saveRepositoryAs(String location);

    OperationOutcome openRepository(String location);

    boolean hasSaveLocation();

    boolean hasUnsavedChanges();
}
