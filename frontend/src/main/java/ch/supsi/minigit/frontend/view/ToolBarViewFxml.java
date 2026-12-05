package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import javafx.beans.property.BooleanProperty;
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


    public ToolBarViewFxml(Map<String, Command> commands, MessageProvider messages) {
        FxmlViewLoader.load("/toolbar.fxml", this, messages);
        this.createBehaviour(commands);
    }


    @Override
    public Node getNode() {
        return this.toolBar;
    }

    private void createBehaviour(Map<String, Command> commands) {
        NewRepositoryCommand newRepoCommand = (NewRepositoryCommand) commands.get("newRepositoryCommand");

        this.newButton.setOnAction(event -> newRepoCommand.execute());

        this.saveButton.setOnAction(event -> commands.get("saveRepositoryCommand").execute());

        this.saveAsButton.setOnAction(event -> commands.get("saveRepositoryAsCommand").execute());

        this.newBranchButton.setOnAction(event -> commands.get("newBranchCommand").execute());

        this.newFileButton.setOnAction(event -> commands.get("newFileCommand").execute());

        this.editFileButton.setOnAction(event -> commands.get("editFileCommand").execute());

        this.saveFileButton.setOnAction(event -> commands.get("saveFileCommand").execute());

        this.resetButton.setOnAction(event -> commands.get("resetFileCommand").execute());

        this.deleteFileButton.setOnAction(event -> commands.get("deleteCurrentFileCommand").execute());

    }

    // the buttons that make sense only with an active repository
    @Override
    public List<BooleanProperty> repositoryWidgets() {
        return List.of(saveButton.disableProperty(), saveAsButton.disableProperty(),
                newBranchButton.disableProperty(), newFileButton.disableProperty());
    }

    // edit and delete file need a file in the current branch, not only a repository
    @Override
    public List<BooleanProperty> fileWidgets() {
        return List.of(editFileButton.disableProperty(), deleteFileButton.disableProperty());
    }

    // save and reset are not repository buttons: they are enabled only while the shown file has unsaved edits
    @Override
    public List<BooleanProperty> pendingEditsWidgets() {
        return List.of(saveFileButton.disableProperty(), resetButton.disableProperty());
    }

}
