package ch.supsi.minigit.backend.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class BranchListResult {

    private final List<String> branchNames;
    private final String currentBranchName;
    private final OperationOutcome error;

    public BranchListResult(List<String> branchNames, String currentBranchName, OperationOutcome error) {
        this.branchNames = branchNames;
        this.currentBranchName = currentBranchName;
        this.error = error;
    }

    public static BranchListResult of(List<String> branchNames, String currentBranchName) {
        List<String> branchNamesCopy = List.copyOf(Objects.requireNonNull(branchNames, "branchNames must not be null"));
        Objects.requireNonNull(currentBranchName, "currentBranchName must not be null");
        if (!branchNamesCopy.contains(currentBranchName)) {
            throw new IllegalArgumentException("currentBranchName must be one of the branchNames");
        }
        return new BranchListResult(branchNamesCopy, currentBranchName, null);
    }


    public static BranchListResult error(OperationOutcome error) {
        Objects.requireNonNull(error, "error must not be null");
        if (!error.isError()) {
            throw new IllegalArgumentException("the outcome must be an error");
        }
        return new BranchListResult(List.of(), null, error);
    }

    public boolean success() {
        return error == null;
    }

    public List<String> branchNames() {
        return branchNames;
    }

    public Optional<String> currentBranchName() {
        return Optional.ofNullable(currentBranchName);
    }

    public Optional<OperationOutcome> error() {
        return Optional.ofNullable(error);
    }

}
