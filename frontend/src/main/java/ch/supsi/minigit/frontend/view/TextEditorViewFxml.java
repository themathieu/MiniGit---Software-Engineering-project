package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.event.CurrentFileChangedEvent;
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

    public TextEditorViewFxml(Map<String, Command> commands) {
        FxmlViewLoader.load("/texteditorview.fxml", this);
        this.createBehaviour(commands);
    }


    private void createBehaviour(Map<String, Command> commands) {
        this.fileEditor.setEditable(false);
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
                event -> this.fileEditor.setText(event.content()));
    }

}
