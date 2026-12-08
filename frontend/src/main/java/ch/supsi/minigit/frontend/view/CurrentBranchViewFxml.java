package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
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

    public CurrentBranchViewFxml(MessageProvider messages) {
        FxmlViewLoader.load("/currentbranchview.fxml", this, messages);
    }

    @Override
    public Node getNode() {
        return this.currentBranchContainerPane;
    }

    @Override
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onRepositoryChanged, RepositoryChangedEvent.class);
    }

    private void onRepositoryChanged(RepositoryChangedEvent event) {
        if (event.active()) {
            this.currentBranchName.setText(event.currentBranchName());
        }
    }

}
