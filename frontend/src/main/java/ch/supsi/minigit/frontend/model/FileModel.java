package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.FileContentResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.CurrentFileChangedEvent;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.operation.FileOperations;

import java.util.List;
import java.util.Objects;

// file actions of the GUI (new, select, delete, and later edit/save/reset): runs the operation, then reports its outcome
public class FileModel implements FileEventHandler {

    private final FileOperations files;
    private final ModelEventPublisher events;

    private String currentFileName = "";

    public FileModel(FileOperations files, ModelEventPublisher events) {
        this.files = Objects.requireNonNull(files, "files must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");

        this.events.subscribe(FilesChangedEvent.class, event -> this.onFilesChanged(event.fileNames()));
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

    @Override
    public void selectFile(String fileName) {
        FileContentResult result = this.files.readFile(fileName);
        result.content().ifPresentOrElse(
                content -> this.show(fileName, content),
                () -> {
                    this.clear();
                    this.events.publish(new OperationCompletedEvent(result.error().orElseThrow()));
                });
    }

    public String getCurrentFileName() {
        return currentFileName;
    }

    private void onFilesChanged(List<String> fileNames) {
        if (!this.currentFileName.isEmpty() && !fileNames.contains(this.currentFileName)) {
            this.clear();
        }
    }

    private void show(String fileName, String content) {
        this.currentFileName = fileName;
        this.events.publish(new CurrentFileChangedEvent(fileName, content));
    }

    private void clear() {
        this.currentFileName = "";
        this.events.publish(CurrentFileChangedEvent.none());
    }

}