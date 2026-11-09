package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.model.event.ModelEventSource;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;

import java.util.List;
import java.util.Map;

public class ToolBarViewFxml implements ControlledFxView {

    @FXML
    private ToolBar toolBar;

    @FXML
    private Button newButton;
    @FXML
    private Button saveButton;
    @FXML
    private Button saveAsButton;
    @FXML
    private Button newBranchButton;
    @FXML
    private Button newFileButton;
    @FXML
    private Button editFileButton;
    @FXML
    private Button saveFileButton;
    @FXML
    private Button resetButton;
    @FXML
    private Button deleteFileButton;
    @FXML
    private Button preferencesButton;
    @FXML
    private Button commitButton;

    public ToolBarViewFxml(Map<String, Command> commands) {
        FxmlViewLoader.load("/toolbar.fxml", this);
        this.createBehaviour(commands);
    }


    @Override
    public Node getNode() {
        return this.toolBar;
    }

    private void createBehaviour(Map<String, Command> commands) {
        NewRepositoryCommand newRepoCommand = (NewRepositoryCommand) commands.get("newRepositoryCommand");

        this.newButton.setOnAction(event -> newRepoCommand.execute());

        this.saveButton.setOnAction(event -> commands.get("saveRepository").execute());

        this.newFileButton.setOnAction(event -> commands.get("newFileCommand").execute());

        this.editFileButton.setOnAction(event -> commands.get("editFileCommand").execute());

        this.commitButton.setOnAction(event -> commands.get("commitCommand").execute());

        this.saveFileButton.setOnAction(event -> commands.get("saveFileCommand").execute());

        this.resetButton.setOnAction(event -> commands.get("resetFileCommand").execute());

        this.deleteFileButton.setOnAction(event -> commands.get("deleteCurrentFileCommand").execute());

    }

    // the buttons that make sense only with an active repository
    private List<Button> repositoryButtons() {
        return List.of(saveButton, saveAsButton, newBranchButton, commitButton, newFileButton, editFileButton, deleteFileButton);
    }

    @Override
    public void subscribeTo(ModelEventSource events) {
        events.subscribe(RepositoryChangedEvent.class, this::onRepositoryChanged);
        events.subscribe(EditorStateChangedEvent.class, this::onEditorStateChanged);
    }

    private void onRepositoryChanged(RepositoryChangedEvent event) {
        this.repositoryButtons().forEach(button -> button.setDisable(!event.active()));
    }

    // save and reset are not repository buttons: they are enabled only while the shown file has unsaved edits
    private void onEditorStateChanged(EditorStateChangedEvent event) {
        this.saveFileButton.setDisable(!event.pendingEdits());
        this.resetButton.setDisable(!event.pendingEdits());
    }

}
