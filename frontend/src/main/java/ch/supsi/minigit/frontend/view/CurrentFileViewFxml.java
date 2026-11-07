package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.event.CurrentFileChangedEvent;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventSource;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class CurrentFileViewFxml implements UncontrolledFxView {

    @FXML
    private HBox currentFileContainerPane;

    @FXML
    private Label currentFileLabel;

    @FXML
    private Label currentFileName;

    public CurrentFileViewFxml() {
        FxmlViewLoader.load("/currentfileview.fxml", this);
        this.currentFileName.setText("current file name");
    }

    @Override
    public Node getNode() {
        return this.currentFileContainerPane;
    }

    @Override
    public void subscribeTo(ModelEventSource events) {
        events.subscribe(CurrentFileChangedEvent.class,
                event -> this.currentFileName.setText(event.fileName()));
        events.subscribe(EditorStateChangedEvent.class,
                event -> this.currentFileName.setText(event.pendingEdits() ? event.fileName() + " *" : event.fileName()));
    }

}
