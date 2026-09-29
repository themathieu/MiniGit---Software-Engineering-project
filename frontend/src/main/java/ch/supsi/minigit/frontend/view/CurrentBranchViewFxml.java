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

    private static CurrentBranchViewFxml myself;

    private MiniGitModel miniGitModel;

    @FXML
    private HBox currentBranchContainerPane;

    @FXML
    private Label currentBranchLabel;

    @FXML
    private Label currentBranchName;

    private CurrentBranchViewFxml() {}

    public static CurrentBranchViewFxml getInstance() {
        if (myself == null) {
            myself = new CurrentBranchViewFxml();

            try {
                URL fxmlUrl = CurrentBranchViewFxml.class.getResource("/currentbranchview.fxml");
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
    public void initialize(AbstractModel model) {
        this.currentBranchName.setText("current branch name");
        this.miniGitModel = (MiniGitModel) model;
    }

    @Override
    public Node getNode() {
        return this.currentBranchContainerPane;
    }

    @Override
    public void update() {
        // get your data from the model, if needed, then update this view here
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        Date date = new Date(System.currentTimeMillis());
        this.currentBranchName.setText("updated on..." + dateFormat.format(date) + "\n");
    }

}
