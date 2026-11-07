package ch.supsi.minigit.frontend.command;

import java.util.List;
import java.util.Objects;

// what the user typed in the commit dialog: the message and the files to commit (no validation here: the backend refuses
// an empty message or an empty selection and the outcome is shown in the feedback bar)
public record CommitRequest(String message, List<String> fileNames) {

    public CommitRequest {
        Objects.requireNonNull(message, "message must not be null");
        fileNames = List.copyOf(fileNames);
    }
}
