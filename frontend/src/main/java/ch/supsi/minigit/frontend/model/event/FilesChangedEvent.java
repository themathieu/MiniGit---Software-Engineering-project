package ch.supsi.minigit.frontend.model.event;

import java.util.List;

// the files of the current branch, after an operation that may have changed them
public record FilesChangedEvent(List<String> fileNames, List<String> uncommittedFileNames) implements ModelEvent {

    public FilesChangedEvent(List<String> fileNames) {
        this(fileNames, List.of());
    }

    public FilesChangedEvent {
        fileNames = List.copyOf(fileNames);
        uncommittedFileNames = List.copyOf(uncommittedFileNames);
    }
}
