package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.operation.FileOperations;

import java.util.List;
import java.util.Objects;

// file actions of the GUI (new file, and later edit/save/reset/delete): runs the operation, then reports its outcome
public class FileModel implements FileEventHandler {

    private final FileOperations files;
    private final ModelEventPublisher events;

    public FileModel(FileOperations files, ModelEventPublisher events) {
        this.files = Objects.requireNonNull(files, "files must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");
    }

    @Override
    public OperationOutcome createNewFile(String fileName) {
        OperationOutcome outcome = this.files.addFiles(List.of(fileName));
        this.events.publish(new OperationCompletedEvent(outcome));
        return outcome;
    }

    @Override
    public OperationOutcome deleteFile(String fileName) {
        OperationOutcome outcome = this.files.removeFiles(List.of(fileName));
        this.events.publish(new OperationCompletedEvent(outcome));
        return outcome;
    }


}
