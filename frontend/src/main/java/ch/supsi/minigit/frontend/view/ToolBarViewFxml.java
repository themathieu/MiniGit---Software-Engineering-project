package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToolBar;

import java.util.List;
import java.util.Map;

public class ToolBarViewFxml implements ControlledFxView {

    private final MiniGitModel miniGitModel;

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

    public ToolBarViewFxml(Map<String, Command> commands, MiniGitModel miniGitModel) {
        this.miniGitModel = miniGitModel;
        FxmlViewLoader.load("/toolbar.fxml", this);
        this.createBehaviour(commands);
    }


    @Override
    public Node getNode() {
        return this.toolBar;
    }

    private void createBehaviour(Map<String, Command> commands) {
        NewRepositoryCommand newRepoCommand = (NewRepositoryCommand) commands.get("newRepositoryCommand");

        this.newButton.setOnAction(event -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("New Repository");
            dialog.setHeaderText("Create a new repository");
            dialog.setContentText("Repository name:");

            dialog.showAndWait().ifPresent(name -> {
                newRepoCommand.setRepositoryName(name);
                newRepoCommand.execute();
            });
        });

        this.saveButton.setOnAction(event -> commands.get("saveRepository").execute());
    }

    // the buttons that make sense only with an active repository
    private List<Button> repositoryButtons() {
        return List.of(saveButton, saveAsButton, newBranchButton, newFileButton, editFileButton, saveFileButton, resetButton, deleteFileButton);
    }

    @Override
    public void update() {
        boolean hasActiveRepository = miniGitModel.hasActiveRepository();
        this.repositoryButtons().forEach(button -> button.setDisable(!hasActiveRepository));
    }

}
