package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;

import java.util.List;
import java.util.Map;

public class MenuBarViewFxml implements ControlledFxView {

    private final MiniGitModel miniGitModel;

    @FXML
    private MenuBar menuBar;

    @FXML
    private Menu fileMenu;
    @FXML
    private Menu editMenu;
    @FXML
    private Menu helpMenu;

    @FXML
    private MenuItem newMenuItem;
    @FXML
    private MenuItem openMenuItem;
    @FXML
    private MenuItem saveMenuItem;
    @FXML
    private MenuItem saveAsMenuItem;
    @FXML
    private MenuItem quitMenuItem;
    @FXML
    private MenuItem newBranchMenuItem;
    @FXML
    private MenuItem newFileMenuItem;
    @FXML
    private MenuItem editFileMenuItem;
    @FXML
    private MenuItem saveFileMenutItem;
    @FXML
    private MenuItem resetFileMenuItem;
    @FXML
    private MenuItem deleteFileMenuItem;
    @FXML
    private MenuItem preferencesMenuItem;
    @FXML
    private MenuItem aboutMenuItem;
    @FXML
    private MenuItem helpMenuItem;

    public MenuBarViewFxml(Map<String, Command> commands, MiniGitModel miniGitModel) {
        this.miniGitModel = miniGitModel;
        FxmlViewLoader.load("/menubar.fxml", this);
        this.createBehaviour(commands);
    }


    private void createBehaviour(Map<String, Command> commands) {
        NewRepositoryCommand newRepoCommand = (NewRepositoryCommand) commands.get("newRepositoryCommand");

        this.newMenuItem.setOnAction(event -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("New Repository");
            dialog.setHeaderText("Create a new repository");
            dialog.setContentText("Repository name:");

            dialog.showAndWait().ifPresent(name -> {
                newRepoCommand.setRepositoryName(name);
                newRepoCommand.execute();
            });
        });

        this.saveMenuItem.setOnAction(event -> commands.get("saveFileSystem").execute());
    }

    @Override
    public Node getNode() {
        return this.menuBar;
    }

    // the menu items that make sense only with an active repository
    private List<MenuItem> repositoryMenuItems() {
        return List.of(saveMenuItem, saveAsMenuItem, newBranchMenuItem, newFileMenuItem, editFileMenuItem, saveFileMenutItem, resetFileMenuItem, deleteFileMenuItem);
    }

    @Override
    public void update() {
        boolean noRepository = !this.miniGitModel.hasActiveRepository();
        this.repositoryMenuItems().forEach(item -> item.setDisable(noRepository));
    }

}
