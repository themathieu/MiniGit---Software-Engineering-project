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

public class TextEditorViewFxml implements ControlledFxView {

    private static TextEditorViewFxml myself;

    private MiniGitModel miniGitModel;

    @FXML
    private ScrollPane textEditorContainerPane;

    @FXML
    private TextArea fileEditor;

    private TextEditorViewFxml() {}

    public static TextEditorViewFxml getInstance() {
        if (myself == null) {
            myself = new TextEditorViewFxml();

            try {
                URL fxmlUrl = TextEditorViewFxml.class.getResource("/texteditorview.fxml");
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
        // ...
    }

    @Override
    public Node getNode() {
        return this.textEditorContainerPane;
    }

    @Override
    public void update() {
        // ...
        ;
    }

}
