package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CurrentBranchViewFxml implements UncontrolledFxView {

    private MiniGitModel miniGitModel;

    @FXML
    private HBox currentBranchContainerPane;

    @FXML
    private Label currentBranchLabel;

    @FXML
    private Label currentBranchName;

    public CurrentBranchViewFxml(MiniGitModel miniGitModel) {
        this.miniGitModel = miniGitModel;
        FxmlViewLoader.load("/currentbranchview.fxml", this);
        this.currentBranchName.setText("current branch name");
    }

    @Override
    public Node getNode() {
        return this.currentBranchContainerPane;
    }

    @Override
    public void update() {
        // get your data from the model, if needed, then update this view here
        this.miniGitModel.getCurrentBranchName().ifPresent(branch -> {
            this.currentBranchName.setText(branch);
        });
    }

}
