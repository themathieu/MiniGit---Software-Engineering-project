package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.FileContentResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.frontend.model.event.*;
import ch.supsi.minigit.frontend.model.operation.FileOperations;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

// file actions of the GUI (new, select, edit, save, delete, reset): runs the operation, then reports its outcome
public class FileModel implements FileEventHandler, UnsavedChanges {

    public static final String NO_FILE_SELECTED_KEY = "error.file.none.selected";
    public static final String FILE_RESET_KEY = "files.reset";
    public static final String PENDING_EDITS_KEY = "error.file.pending.edits";
    public static final String FILE_REMOVED_KEY = "error.file.removed";

    private final FileOperations files;
    private final ModelEventPublisher events;

    private String currentFileName = "";

    private String savedContent = "";

    private boolean editing;

    private String pendingContent;

    private Set<String> removedFileNames = Set.of();

    // the last state published: the old value of the next EditorStateChangedEvent (null before the first one)
    private EditorState publishedEditorState;

    public FileModel(FileOperations files, ModelEventPublisher events) {
        this.files = Objects.requireNonNull(files, "files must not be null");
        this.events = Objects.requireNonNull(events, "events must not be null");

        this.events.addObserver(this::onFilesChanged, FilesChangedEvent.class);
        this.events.addObserver(this::onRepositoryReplaced, RepositoryReplacedEvent.class);
    }

    @Override
    public void createNewFile(String fileName) {
        OperationOutcome outcome = this.files.addFiles(List.of(fileName));
        this.events.fireEvent(new OperationCompletedEvent(this, outcome));
    }

    @Override
    public void deleteFile(String fileName) {
        OperationOutcome outcome = this.files.removeFiles(List.of(fileName));
        this.events.fireEvent(new OperationCompletedEvent(this, outcome));
    }

    @Override
    public void selectFile(String fileName) {
        if (this.hasPendingEdits()) {
            if (!fileName.equals(this.currentFileName)) {
                this.events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.error(PENDING_EDITS_KEY, this.currentFileName)));
                this.events.fireEvent(new FileSelectionRejectedEvent(this, this.currentFileName));
            }
            return;
        }
        if (this.removedFileNames.contains(fileName)) {
            this.events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.error(FILE_REMOVED_KEY, fileName)));
            this.events.fireEvent(new FileSelectionRejectedEvent(this, this.currentFileName));
            return;
        }
        FileContentResult result = this.files.readFile(fileName);
        result.content().ifPresentOrElse(
                content -> this.show(fileName, content),
                () -> {
                    this.clear();
                    this.events.fireEvent(new OperationCompletedEvent(this, result.error().orElseThrow()));
                });
    }

    @Override
    public void editFile() {
        if (this.currentFileName.isEmpty()) {
            this.events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.error(NO_FILE_SELECTED_KEY)));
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
        this.pendingContent = content.equals(this.savedContent) ? null : content;

        // dropped by the Subject unless the unsaved mark changed
        this.publishEditorState();
    }

    @Override
    public void saveFile() {
        if (this.currentFileName.isEmpty()) {
            this.events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.error(NO_FILE_SELECTED_KEY)));
            return;
        }

        String content = this.hasPendingEdits() ? this.pendingContent : this.savedContent;
        OperationOutcome outcome = this.files.saveFile(this.currentFileName, content);
        if (outcome.success()) {
            this.savedContent = content;
            this.pendingContent = null;
            this.publishEditorState();
        }

        this.events.fireEvent(new OperationCompletedEvent(this, outcome));
    }

    @Override
    public void resetFile() {
        if (this.currentFileName.isEmpty()) {
            this.events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.error(NO_FILE_SELECTED_KEY)));
            return;
        }

        if (this.hasPendingEdits()) {
            this.pendingContent = null;
            this.events.fireEvent(new CurrentFileChangedEvent(this, this.currentFileName, this.savedContent));
            this.publishEditorState();
        }

        this.events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.success(FILE_RESET_KEY, this.currentFileName)));
    }

    @Override
    public void deleteCurrentFile() {
        if (this.currentFileName.isEmpty()) {
            this.events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.error(NO_FILE_SELECTED_KEY)));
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

    private void onFilesChanged(FilesChangedEvent event) {
        this.removedFileNames = event.pendingFiles().stream()
                .filter(file -> file.change() == PendingChange.REMOVED)
                .map(PendingFile::name)
                .collect(Collectors.toUnmodifiableSet());
        if (this.currentFileName.isEmpty()) {
            return;
        }
        if (!event.fileNames().contains(this.currentFileName)) {
            this.clear();
        } else if (!this.hasPendingEdits()) {
            this.reloadCurrentFile();
        }
    }

    private void reloadCurrentFile() {
        this.files.readFile(this.currentFileName).content()
                .filter(content -> !content.equals(this.savedContent))
                .ifPresent(content -> this.show(this.currentFileName, content));
    }

    private void onRepositoryReplaced(RepositoryReplacedEvent event) {
        if (!this.currentFileName.isEmpty()) {
            this.clear();
        }
    }

    private void show(String fileName, String content) {
        this.currentFileName = fileName;
        this.savedContent = content;
        this.editing = false;
        this.pendingContent = null;
        this.events.fireEvent(new CurrentFileChangedEvent(this, fileName, content));
        this.publishEditorState();
    }

    private void clear() {
        this.show("", "");
    }

    private void publishEditorState() {
        EditorState oldState = this.publishedEditorState;
        this.publishedEditorState = new EditorState(this.currentFileName, this.editing, this.hasPendingEdits());
        this.events.fireEvent(new EditorStateChangedEvent(this, oldState, this.publishedEditorState));
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.hasPendingEdits();
    }

}