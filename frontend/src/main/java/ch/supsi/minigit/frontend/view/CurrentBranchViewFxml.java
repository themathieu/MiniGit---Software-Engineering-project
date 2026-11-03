package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.event.ModelEventSource;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class CurrentBranchViewFxml implements UncontrolledFxView {

    @FXML
    private HBox currentBranchContainerPane;

    @FXML
    private Label currentBranchLabel;

    @FXML
    private Label currentBranchName;

    public CurrentBranchViewFxml() {
        FxmlViewLoader.load("/currentbranchview.fxml", this);
        this.currentBranchName.setText("current branch name");
    }

    @Override
    public Node getNode() {
        return this.currentBranchContainerPane;
    }

    @Override
    public void subscribeTo(ModelEventSource events) {
        events.subscribe(RepositoryChangedEvent.class, this::onRepositoryChanged);
    }

    private void onRepositoryChanged(RepositoryChangedEvent event) {
        if (event.active()) {
            this.currentBranchName.setText(event.currentBranchName());
        }
    }

}
