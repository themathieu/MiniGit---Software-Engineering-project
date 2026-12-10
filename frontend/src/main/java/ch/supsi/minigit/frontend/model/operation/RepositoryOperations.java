package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.OperationOutcome;

public interface RepositoryOperations {

    OperationOutcome createRepository();

    OperationOutcome createBranch(String branchName);

    boolean hasUnsavedChanges();

    OperationOutcome saveRepository();

    OperationOutcome saveRepositoryAs(String location);

    OperationOutcome openRepository(String location);

    boolean hasSaveLocation();

    OperationOutcome checkPersistence();

}
