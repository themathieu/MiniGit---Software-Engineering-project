package ch.supsi.minigit.backend.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class BranchStatusResult {

    private final List<PendingFile> pendingFiles;
    private final OperationOutcome error;

    private BranchStatusResult(List<PendingFile> pendingFiles, OperationOutcome error) {
        this.pendingFiles = pendingFiles;
        this.error = error;
    }

    public static BranchStatusResult of(List<PendingFile> pendingFiles) {
        return new BranchStatusResult(List.copyOf(Objects.requireNonNull(pendingFiles, "pendingFiles must not be null")), null);
    }

    public static BranchStatusResult error(OperationOutcome error) {
        Objects.requireNonNull(error, "error must not be null");
        if (!error.isError()) {
            throw new IllegalArgumentException("the outcome must be an error");
        }
        return new BranchStatusResult(List.of(), error);
    }

    public boolean success() {
        return error == null;
    }

    public List<PendingFile> pendingFiles() {
        return pendingFiles;
    }

    public Optional<OperationOutcome> error() {
        return Optional.ofNullable(error);
    }
}