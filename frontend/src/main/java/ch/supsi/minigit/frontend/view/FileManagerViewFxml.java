package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class FileManagerViewFxml implements ControlledFxView {

    private static FileManagerViewFxml myself;

    private MiniGitModel miniGitModel;

    @FXML
    private ListView<String> fileManagerView;

    private ContextMenu contextMenu;

    private MenuItem editMenuItem;

    private MenuItem saveMenuItem;

    private MenuItem resetMenuItem;

    private MenuItem deleteMenuItem;

    private FileManagerViewFxml() {
        this.editMenuItem = new MenuItem("Edit");
        this.saveMenuItem = new MenuItem("Save");
        this.resetMenuItem = new MenuItem("Reset");
        this.deleteMenuItem = new MenuItem("Delete");

        this.contextMenu = new ContextMenu();
        this.contextMenu.getItems().addAll(
                this.editMenuItem,
                this.saveMenuItem,
                this.resetMenuItem,
                this.deleteMenuItem
        );
    }

    public static FileManagerViewFxml getInstance() {
        if (myself == null) {
            myself = new FileManagerViewFxml();

            try {
                URL fxmlUrl = FileManagerViewFxml.class.getResource("/filemanagerview.fxml");
                if (fxmlUrl != null) {
                    FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
                    fxmlLoader.setController(myself);
                    fxmlLoader.load();
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, AbstractModel model) {
        this.createBehaviour(commands);
        this.miniGitModel = (MiniGitModel) model;
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        // edit file
        this.fileManagerView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                String selected = fileManagerView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    // install file edit command...
                    // ...
                    // for now just print out a debug line
                    System.out.println("double clicked on..." + selected);
                }
            }
        });

        this.fileManagerView.setCellFactory(listView -> {
            ListCell<String> cell = new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item);
                }
            };

            cell.setOnContextMenuRequested(e -> {
                if (contextMenu.isShowing()) {
                    contextMenu.hide();
                } else {
                    contextMenu.show(cell, e.getScreenX(), e.getScreenY());
                }
            });

            return cell;
        });

        // install
    }

    @Override
    public Node getNode() {
        return this.fileManagerView;
    }

    @Override
    public void update() {
        // ,,,
        ;
    }
}
