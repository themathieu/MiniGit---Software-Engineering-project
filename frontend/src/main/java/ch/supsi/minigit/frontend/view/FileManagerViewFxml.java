package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.DeleteFileCommand;
import ch.supsi.minigit.frontend.command.SelectFileCommand;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.event.*;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
import javafx.beans.property.BooleanProperty;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileManagerViewFxml implements ControlledFxView {

    @FXML
    private ListView<String> fileManagerView;

    private ContextMenu contextMenu;

    private MenuItem editMenuItem;

    private MenuItem saveMenuItem;

    private MenuItem resetMenuItem;

    private MenuItem deleteMenuItem;

    private Map<String, PendingChange> pendingChanges = Map.of();

    private boolean restoringSelection;

    public FileManagerViewFxml(Map<String, Command> commands, MessageProvider messages) {
        this.editMenuItem = new MenuItem(messages.message("file.context.edit"));
        this.saveMenuItem = new MenuItem(messages.message("file.context.save"));
        this.resetMenuItem = new MenuItem(messages.message("file.context.reset"));
        this.deleteMenuItem = new MenuItem(messages.message("file.context.delete"));



        // enabled only while the shown file has unsaved edits
        this.saveMenuItem.setDisable(true);
        this.resetMenuItem.setDisable(true);


        this.editMenuItem.setId("fileEditContextMenuItem");
        this.saveMenuItem.setId("fileSaveContextMenuItem");
        this.resetMenuItem.setId("fileResetContextMenuItem");
        this.deleteMenuItem.setId("fileDeleteContextMenuItem");

        this.contextMenu = new ContextMenu();
        this.contextMenu.getItems().addAll(
                this.editMenuItem,
                this.saveMenuItem,
                this.resetMenuItem,
                this.deleteMenuItem
        );

        FxmlViewLoader.load("/filemanagerview.fxml", this);
        this.createBehaviour(commands);
    }


    private void createBehaviour(Map<String, Command> commands) {
        this.fileManagerView.setCellFactory(listView -> {
            ListCell<String> cell = new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item);
                    PendingChange change = empty || item == null ? null : pendingChanges.get(item);
                    if (change == PendingChange.REMOVED) {
                        setTextFill(Color.RED);
                    } else if (change == PendingChange.NEW || change == PendingChange.MODIFIED) {
                        setTextFill(Color.BLUE);
                    } else {
                        setTextFill(Color.BLACK);
                    }
                }
            };

            // edit file
            cell.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2
                        && !cell.isEmpty() && !isRemoved(cell.getItem())) {
                    commands.get("editFileCommand").execute();
                }
            });

            cell.setOnContextMenuRequested(e -> {
                if (cell.isEmpty() || isRemoved(cell.getItem())) {
                    contextMenu.hide();
                    return;
                }
                if (contextMenu.isShowing()) {
                    contextMenu.hide();
                } else {
                    contextMenu.show(cell, e.getScreenX(), e.getScreenY());
                }
            });

            return cell;
        });

        // edit file (context menu)
        this.editMenuItem.setOnAction(event -> commands.get("editFileCommand").execute());

        // save file (context menu)
        this.saveMenuItem.setOnAction(event -> commands.get("saveFileCommand").execute());

        // reset file (context menu)
        this.resetMenuItem.setOnAction(event -> commands.get("resetFileCommand").execute());

        // delete file: the selected file is handed to the command, which asks for confirmation
        DeleteFileCommand deleteFileCommand = (DeleteFileCommand) commands.get("deleteFileCommand");
        this.deleteMenuItem.setOnAction(event -> {
            String selected = this.fileManagerView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteFileCommand.setFileName(selected);
                deleteFileCommand.execute();
            }
        });

        SelectFileCommand selectFileCommand = (SelectFileCommand) commands.get("selectFileCommand");
        this.fileManagerView.getSelectionModel().selectedItemProperty().addListener((observable, previous, selected) -> {
            if (!this.restoringSelection && selected != null) {
                selectFileCommand.setFileName(selected);
                selectFileCommand.execute();
            }
        });
    }

    @Override
    public Node getNode() {
        return this.fileManagerView;
    }

    @Override
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onFilesChanged, FilesChangedEvent.class);
        events.addObserver(this::onFileSelectionRejected, FileSelectionRejectedEvent.class);
    }

    @Override
    public List<BooleanProperty> repositoryWidgets() {
        return List.of(this.fileManagerView.disableProperty());
    }

    // the context menu items Save and Reset: enabled only while the shown file has unsaved edits
    @Override
    public List<BooleanProperty> pendingEditsWidgets() {
        return List.of(this.saveMenuItem.disableProperty(), this.resetMenuItem.disableProperty());
    }

    private void onFilesChanged(FilesChangedEvent event) {
        this.showFiles(event.fileNames(), event.pendingFiles());
    }

    private void onFileSelectionRejected(FileSelectionRejectedEvent event) {
        Platform.runLater(() -> {
            this.restoringSelection = true;
            try {
                if (event.currentFileName().isEmpty()) {
                    this.fileManagerView.getSelectionModel().clearSelection();
                } else {
                    this.fileManagerView.getSelectionModel().select(event.currentFileName());
                }
            } finally {
                this.restoringSelection = false;
            }
        });
    }

    private boolean isRemoved(String fileName) {
        return fileName != null && this.pendingChanges.get(fileName) == PendingChange.REMOVED;
    }

    private void showFiles(List<String> fileNames, List<PendingFile> pendingFiles) {
        String selected = this.fileManagerView.getSelectionModel().getSelectedItem();
        Map<String, PendingChange> changes = new HashMap<>();
        List<String> displayed = new ArrayList<>(fileNames);
        for (PendingFile pending : pendingFiles) {
            changes.put(pending.name(), pending.change());
            if (pending.change() == PendingChange.REMOVED && !displayed.contains(pending.name())) {
                displayed.add(pending.name());
            }
        }
        this.pendingChanges = Map.copyOf(changes);
        this.fileManagerView.getItems().setAll(displayed);

        if (selected != null && fileNames.contains(selected)) {
            this.fileManagerView.getSelectionModel().select(selected);
        }
    }
}
