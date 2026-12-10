package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.event.CurrentFileChangedEvent;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
import javafx.beans.property.BooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        Command editContentCommand = commands.get("editContentCommand");
        this.fileEditor.textProperty().addListener((observable, previous, text) -> {
            if (!this.showingModelContent && this.fileEditor.isEditable()) {
                editContentCommand.execute();
            }
        });
    }

    public Optional<String> editorContent() {
        return Optional.ofNullable(this.fileEditor.getText());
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
        events.addObserver(this::onCurrentFileChanged, CurrentFileChangedEvent.class);
        events.addObserver(this::onEditorStateChanged, EditorStateChangedEvent.class);
    }

    @Override
    public List<BooleanProperty> repositoryWidgets() {
        return List.of(this.textEditorContainerPane.disableProperty());
    }

    @Override
    public List<BooleanProperty> pendingEditsExemptWidgets() {
        return List.of(this.textEditorContainerPane.disableProperty());
    }

    private void onCurrentFileChanged(CurrentFileChangedEvent event) {
        this.showContent(event.content());
    }

    private void onEditorStateChanged(EditorStateChangedEvent event) {
        this.fileEditor.setEditable(event.editing());
    }

}
