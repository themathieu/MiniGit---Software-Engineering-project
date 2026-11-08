package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.FileContentResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.*;
import ch.supsi.minigit.frontend.model.operation.FileOperations;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

// file actions of the GUI (new, select, edit, save, delete, reset): runs the operation, then reports its outcome
public class FileModel implements FileEventHandler {

    public static final String NO_FILE_SELECTED_KEY = "error.file.none.selected";
    public static final String FILE_RESET_KEY = "files.reset";
    public static final String PENDING_EDITS_KEY = "error.file.pending.edits";

    private final FileOperations files;
    private final ModelEventPublisher events;

    private String currentFileName = "";

    private String savedContent = "";

    private boolean editing;

    private String pendingContent;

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
        if (this.hasPendingEdits()) {
            if (!fileName.equals(this.currentFileName)) {
                this.events.publish(new OperationCompletedEvent(OperationOutcome.error(PENDING_EDITS_KEY, this.currentFileName)));
                this.events.publish(new FileSelectionRejectedEvent(this.currentFileName));
            }
            return;
        }
        FileContentResult result = this.files.readFile(fileName);
        result.content().ifPresentOrElse(
                content -> this.show(fileName, content),
                () -> {
                    this.clear();
                    this.events.publish(new OperationCompletedEvent(result.error().orElseThrow()));
                });
    }

    @Override
    public void editFile() {
        if (this.currentFileName.isEmpty()) {
            this.events.publish(new OperationCompletedEvent(OperationOutcome.error(NO_FILE_SELECTED_KEY)));
            return;
        }
        if (!this.editing) {
            this.editing = true;
            this.publishEditorState();
        }
    }

    @Override
    public void editContent(String content) {
        Objects.requireNonNull(content, "content must not be null");
        if (!this.editing) {
            return;
        }
        boolean hadPendingEdits = this.hasPendingEdits();
        this.pendingContent = content.equals(this.savedContent) ? null : content;

        if (hadPendingEdits != this.hasPendingEdits()) {
            this.publishEditorState();
        }
    }

    @Override
    public void saveFile() {
        if (this.currentFileName.isEmpty()) {
            this.events.publish(new OperationCompletedEvent(OperationOutcome.error(NO_FILE_SELECTED_KEY)));
            return;
        }

        String content = this.hasPendingEdits() ? this.pendingContent : this.savedContent;
        OperationOutcome outcome = this.files.saveFile(this.currentFileName, content);
        if (outcome.success()) {
            boolean hasPendingEdits = this.hasPendingEdits();
            this.savedContent = content;
            this.pendingContent = null;
            if (hasPendingEdits) {
                this.publishEditorState();
            }
        }

        this.events.publish(new OperationCompletedEvent(outcome));
    }

    @Override
    public void resetFile() {
        if (this.currentFileName.isEmpty()) {
            this.events.publish(new OperationCompletedEvent(OperationOutcome.error(NO_FILE_SELECTED_KEY)));
            return;
        }

        if (this.hasPendingEdits()) {
            this.pendingContent = null;
            this.events.publish(new CurrentFileChangedEvent(this.currentFileName, this.savedContent));
            this.publishEditorState();
        }

        this.events.publish(new OperationCompletedEvent(OperationOutcome.success(FILE_RESET_KEY, this.currentFileName)));
    }

    @Override
    public void deleteCurrentFile() {
        if (this.currentFileName.isEmpty()) {
            this.events.publish(new OperationCompletedEvent(OperationOutcome.error(NO_FILE_SELECTED_KEY)));
            return;
        }
        this.deleteFile(this.currentFileName);
    }

    public String getCurrentFileName() {
        return currentFileName;
    }

    public boolean isEditing() {
        return editing;
    }

    public boolean hasPendingEdits() {
        return pendingContent != null;
    }

    public Optional<String> getPendingContent() {
        return Optional.ofNullable(pendingContent);
    }

    private void onFilesChanged(List<String> fileNames) {
        if (!this.currentFileName.isEmpty() && !fileNames.contains(this.currentFileName)) {
            this.clear();
        }
    }

    private void show(String fileName, String content) {
        this.currentFileName = fileName;
        this.savedContent = content;
        this.editing = false;
        this.pendingContent = null;
        this.events.publish(new CurrentFileChangedEvent(fileName, content));
        this.publishEditorState();
    }

    private void clear() {
        this.show("", "");
    }

    private void publishEditorState() {
        this.events.publish(new EditorStateChangedEvent(this.currentFileName, this.editing, this.hasPendingEdits()));
    }

}