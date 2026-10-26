package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.io.IOException;
import java.net.URL;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;

public class UserFeedbackViewFxml implements UncontrolledFxView {

    private MiniGitModel miniGitModel;

    private ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", Locale.getDefault());

    @FXML
    private ScrollPane userFeedbackBarContainerPane;

    @FXML
    private TextFlow userFeedbackBar;

    public UserFeedbackViewFxml(MiniGitModel miniGitModel) {
        this.miniGitModel = miniGitModel;
        FxmlViewLoader.load("/userfeedbackbar.fxml", this);
        this.userFeedbackBar.getChildren().add(new Text("This is the user feedback area...\n"));

    }


    @Override
    public Node getNode() {
        return this.userFeedbackBarContainerPane;
    }


    public void setLanguage(Locale newLanguage) {
        this.bundle = ResourceBundle.getBundle("i18n.messages", newLanguage);
    }

    public void appendTranslatedMessage(String key, boolean success, Object... parameters) {
        String messageTemplate = this.bundle.getString(key);

        String formattedMessage = messageTemplate;
        if(parameters != null && parameters.length > 0) {
            formattedMessage = MessageFormat.format(messageTemplate, parameters);
        }

        Text textNode = new Text(formattedMessage + "\n");
        if(success)
            textNode.setFill(Color.DARKGREEN);
        else
            textNode.setFill(Color.RED);

        this.userFeedbackBar.getChildren().add(textNode);
        this.userFeedbackBarContainerPane.setVvalue(1.0);
    }

    @Override
    public void update() {
        // output of the last command
        this.miniGitModel.consumeLastCommandOutput().forEach(this::appendOutputLine);


        // feedback of the last operation
        this.miniGitModel.consumeLastOutcome().ifPresent(outcome -> {
            if("output.clear".equals(outcome.messageKey()))
                this.userFeedbackBar.getChildren().clear();
            else
                this.appendTranslatedMessage(
                        outcome.messageKey(),
                        outcome.success(),
                        outcome.parameters().toArray()
                );
        });
    }

    private void appendOutputLine(String line) {
        Text textNode = new Text(line + "\n");
        textNode.setFill(Color.BLACK);
        this.userFeedbackBar.getChildren().add(textNode);
        this.userFeedbackBarContainerPane.setVvalue(1.0);
    }

}
