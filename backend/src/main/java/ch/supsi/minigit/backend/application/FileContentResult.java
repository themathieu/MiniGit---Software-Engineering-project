package ch.supsi.minigit.backend.application;

import java.util.Objects;
import java.util.Optional;


public final class FileContentResult {

    private final String content;
    private final OperationOutcome error;

    private FileContentResult(String content, OperationOutcome error) {
        this.content = content;
        this.error = error;
    }

    public static FileContentResult of(String content) {
        return new FileContentResult(Objects.requireNonNull(content, "content must not be null"), null);
    }

    public static FileContentResult error(OperationOutcome error) {
        Objects.requireNonNull(error, "error must not be null");
        if (!error.isError()) {
            throw new IllegalArgumentException("the outcome must be an error");
        }
        return new FileContentResult(null, error);
    }

    public boolean success() {
        return error == null;
    }

    public Optional<String> content() {
        return Optional.ofNullable(content);
    }

    public Optional<OperationOutcome> error() {
        return Optional.ofNullable(error);
    }
}