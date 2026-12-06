package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import javafx.beans.property.BooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;

import java.util.List;
import java.util.Map;

public class MenuBarViewFxml implements ControlledFxView {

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
    private MenuItem saveFileMenuItem;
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

    public MenuBarViewFxml(Map<String, Command> commands, MessageProvider messages) {
        FxmlViewLoader.load("/menubar.fxml", this, messages);
        this.createBehaviour(commands);
    }


    private void createBehaviour(Map<String, Command> commands) {
        NewRepositoryCommand newRepoCommand = (NewRepositoryCommand) commands.get("newRepositoryCommand");

        this.newMenuItem.setOnAction(event -> newRepoCommand.execute());

        this.openMenuItem.setOnAction(event -> commands.get("openRepositoryCommand").execute());

        this.saveMenuItem.setOnAction(event -> commands.get("saveRepositoryCommand").execute());

        this.saveAsMenuItem.setOnAction(event -> commands.get("saveRepositoryAsCommand").execute());

        this.newBranchMenuItem.setOnAction(event -> commands.get("newBranchCommand").execute());

        this.newFileMenuItem.setOnAction(event -> commands.get("newFileCommand").execute());

        this.editFileMenuItem.setOnAction(event -> commands.get("editFileCommand").execute());

        this.saveFileMenuItem.setOnAction(event -> commands.get("saveFileCommand").execute());

        this.resetFileMenuItem.setOnAction(event -> commands.get("resetFileCommand").execute());

        this.deleteFileMenuItem.setOnAction(event -> commands.get("deleteCurrentFileCommand").execute());

        this.preferencesMenuItem.setOnAction(event -> commands.get("preferencesCommand").execute());

        this.aboutMenuItem.setOnAction(event -> commands.get("showAboutCommand").execute());

        this.helpMenuItem.setOnAction(event -> commands.get("showHelpCommand").execute());

        this.quitMenuItem.setOnAction(event -> commands.get("quitCommand").execute());
    }

    @Override
    public Node getNode() {
        return this.menuBar;
    }

    // the menu items that make sense only with an active repository
    @Override
    public List<BooleanProperty> repositoryWidgets() {
        return List.of(saveMenuItem.disableProperty(), saveAsMenuItem.disableProperty(),
                newBranchMenuItem.disableProperty(), newFileMenuItem.disableProperty());
    }

    // edit and delete file need a file in the current branch, not only a repository
    @Override
    public List<BooleanProperty> fileWidgets() {
        return List.of(editFileMenuItem.disableProperty(), deleteFileMenuItem.disableProperty());
    }

    // save and reset are not repository items: they are enabled only while the shown file has unsaved edits
    @Override
    public List<BooleanProperty> pendingEditsWidgets() {
        return List.of(saveFileMenuItem.disableProperty(), resetFileMenuItem.disableProperty());
    }

}
