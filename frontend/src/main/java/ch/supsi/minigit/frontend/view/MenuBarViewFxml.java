package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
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

    public MenuBarViewFxml(Map<String, Command> commands) {
        FxmlViewLoader.load("/menubar.fxml", this);
        this.createBehaviour(commands);
    }


    private void createBehaviour(Map<String, Command> commands) {
        NewRepositoryCommand newRepoCommand = (NewRepositoryCommand) commands.get("newRepositoryCommand");

        this.newMenuItem.setOnAction(event -> newRepoCommand.execute());

        this.newBranchMenuItem.setOnAction(event -> commands.get("newBranchCommand").execute());

        this.newFileMenuItem.setOnAction(event -> commands.get("newFileCommand").execute());

        this.editFileMenuItem.setOnAction(event -> commands.get("editFileCommand").execute());

        this.saveFileMenuItem.setOnAction(event -> commands.get("saveFileCommand").execute());

        this.resetFileMenuItem.setOnAction(event -> commands.get("resetFileCommand").execute());

        this.deleteFileMenuItem.setOnAction(event -> commands.get("deleteCurrentFileCommand").execute());

        this.preferencesMenuItem.setOnAction(event -> commands.get("preferencesCommand").execute());

        this.helpMenuItem.setOnAction(event -> commands.get("showHelpCommand").execute());

    }

    @Override
    public Node getNode() {
        return this.menuBar;
    }

    // the menu items that make sense only with an active repository
    private List<MenuItem> repositoryMenuItems() {
        // save repository / save as stay disabled until the persistence features exist
        return List.of(newBranchMenuItem, newFileMenuItem, editFileMenuItem, deleteFileMenuItem);
    }

    @Override
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onRepositoryChanged, RepositoryChangedEvent.class);
        events.addObserver(this::onEditorStateChanged, EditorStateChangedEvent.class);
    }

    private void onRepositoryChanged(RepositoryChangedEvent event) {
        this.repositoryMenuItems().forEach(item -> item.setDisable(!event.active()));
    }

    // save and reset are not repository items: they are enabled only while the shown file has unsaved edits
    private void onEditorStateChanged(EditorStateChangedEvent event) {
        this.saveFileMenuItem.setDisable(!event.pendingEdits());
        this.resetFileMenuItem.setDisable(!event.pendingEdits());
    }

}
