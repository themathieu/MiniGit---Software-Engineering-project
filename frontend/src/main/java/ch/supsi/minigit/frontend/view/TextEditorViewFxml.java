package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class TextEditorViewFxml implements ControlledFxView {

    private MiniGitModel miniGitModel;

    @FXML
    private ScrollPane textEditorContainerPane;

    @FXML
    private TextArea fileEditor;

    public TextEditorViewFxml(Map<String, Command> commands, MiniGitModel miniGitModel) {
        this.miniGitModel = miniGitModel;
        FxmlViewLoader.load("/texteditorview.fxml", this);
        this.createBehaviour(commands);
    }


    private void createBehaviour(Map<String, Command> commands) {
        // ...
    }

    @Override
    public Node getNode() {
        return this.textEditorContainerPane;
    }

    @Override
    public void update() {
        this.textEditorContainerPane.setDisable(!this.miniGitModel.hasActiveRepository());
    }

}
