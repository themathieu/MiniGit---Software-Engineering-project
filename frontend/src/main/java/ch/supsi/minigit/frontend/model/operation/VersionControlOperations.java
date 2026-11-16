package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.BranchListResult;
import ch.supsi.minigit.backend.application.BranchStatusResult;
import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;

// version control operations shared by the textual commands (commit, branch, checkout, merge)
// They return the backend outcome and never publish it
public interface VersionControlOperations {

    // commits the saved version of the given files with a message; nothing changes in what the views show
    OperationOutcome commit(String message, List<String> names);

    BranchStatusResult branchStatus();

    BranchListResult listBranches();
}
