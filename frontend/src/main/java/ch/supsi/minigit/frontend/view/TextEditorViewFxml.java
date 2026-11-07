package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.EditContentCommand;
import ch.supsi.minigit.frontend.model.event.CurrentFileChangedEvent;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventSource;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import java.util.Map;

public class TextEditorViewFxml implements ControlledFxView {

    @FXML
    private ScrollPane textEditorContainerPane;

    @FXML
    private TextArea fileEditor;


    private boolean showingModelContent;

    public TextEditorViewFxml(Map<String, Command> commands) {
        FxmlViewLoader.load("/texteditorview.fxml", this);
        this.createBehaviour(commands);
    }


    private void createBehaviour(Map<String, Command> commands) {
        this.fileEditor.setEditable(false);

        EditContentCommand editContentCommand = (EditContentCommand) commands.get("editContentCommand");
        this.fileEditor.textProperty().addListener((observable, previous, text) -> {
            if (!this.showingModelContent && this.fileEditor.isEditable()) {
                editContentCommand.setContent(text);
                editContentCommand.execute();
            }
        });
    }

    private void showContent(String content) {
        this.showingModelContent = true;
        this.fileEditor.setText(content);
        this.showingModelContent = false;
    }
    @Override
    public Node getNode() {
        return this.textEditorContainerPane;
    }

    @Override
    public void subscribeTo(ModelEventSource events) {
        events.subscribe(RepositoryChangedEvent.class,
                event -> this.textEditorContainerPane.setDisable(!event.active()));
        events.subscribe(CurrentFileChangedEvent.class,
                event -> this.showContent(event.content()));
        events.subscribe(EditorStateChangedEvent.class,
                event -> this.fileEditor.setEditable(event.editing()));
    }

}
