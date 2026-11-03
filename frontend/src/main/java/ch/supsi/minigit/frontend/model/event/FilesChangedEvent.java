package ch.supsi.minigit.frontend.model.event;

import java.util.List;

// the files of the current branch, after an operation that may have changed them
public record FilesChangedEvent(List<String> fileNames) implements ModelEvent {

    public FilesChangedEvent {
        fileNames = List.copyOf(fileNames);
    }
}
