package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.OperationOutcome;

// repository operations shared by the GUI actions and the textual commands.
// On success they publish the new state; they never publish the outcome (that is the caller's job)
public interface RepositoryOperations {

    OperationOutcome createRepository();

    // creates the branch and switches to it (as checkout -b)
    OperationOutcome createBranch(String branchName);

    boolean hasUnsavedChanges();

    OperationOutcome saveRepository();

    OperationOutcome saveRepositoryAs(String location);

    OperationOutcome openRepository(String location);

    boolean hasSaveLocation();

}
