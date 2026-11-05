package ch.supsi.minigit.backend.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

// result of a query that lists files: the files, or the error outcome that explains why there are none.
public final class FileListResult {

    private final List<FileInfo> files;
    private final OperationOutcome error;

    private FileListResult(List<FileInfo> files, OperationOutcome error) {
        this.files = files;
        this.error = error;
    }

    public static FileListResult of(List<FileInfo> files) {
        return new FileListResult(List.copyOf(Objects.requireNonNull(files, "files must not be null")), null);
    }

    public static FileListResult error(OperationOutcome error) {
        Objects.requireNonNull(error, "error must not be null");
        if (!error.isError()) {
            throw new IllegalArgumentException("the outcome must be an error");
        }
        return new FileListResult(List.of(), error);
    }

    public boolean success() {
        return error == null;
    }

    // the listed files; empty when the query failed
    public List<FileInfo> files() {
        return files;
    }

    public Optional<OperationOutcome> error() {
        return Optional.ofNullable(error);
    }
}
