package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.event.CurrentFileChangedEvent;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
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
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onCurrentFileChanged, CurrentFileChangedEvent.class);
        events.addObserver(this::onEditorStateChanged, EditorStateChangedEvent.class);
    }

    private void onCurrentFileChanged(CurrentFileChangedEvent event) {
        this.currentFileName.setText(event.fileName());
    }

    private void onEditorStateChanged(EditorStateChangedEvent event) {
        this.currentFileName.setText(event.pendingEdits() ? event.fileName() + " *" : event.fileName());
    }

}
