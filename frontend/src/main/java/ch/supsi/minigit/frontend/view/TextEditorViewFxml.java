package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.EditContentCommand;
import ch.supsi.minigit.frontend.model.event.CurrentFileChangedEvent;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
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
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onRepositoryChanged, RepositoryChangedEvent.class);
        events.addObserver(this::onCurrentFileChanged, CurrentFileChangedEvent.class);
        events.addObserver(this::onEditorStateChanged, EditorStateChangedEvent.class);
    }

    private void onRepositoryChanged(RepositoryChangedEvent event) {
        this.textEditorContainerPane.setDisable(!event.active());
    }

    private void onCurrentFileChanged(CurrentFileChangedEvent event) {
        this.showContent(event.content());
    }

    private void onEditorStateChanged(EditorStateChangedEvent event) {
        this.fileEditor.setEditable(event.editing());
    }

}
