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

    private static UserFeedbackViewFxml myself;

    private MiniGitModel miniGitModel;

    private ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", Locale.getDefault());

    @FXML
    private ScrollPane userFeedbackBarContainerPane;

    @FXML
    private TextFlow userFeedbackBar;

    private UserFeedbackViewFxml() {}

    public static UserFeedbackViewFxml getInstance() {
        if (myself == null) {
            myself = new UserFeedbackViewFxml();

            try {
                URL fxmlUrl = UserFeedbackViewFxml.class.getResource("/userfeedbackbar.fxml");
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
        this.miniGitModel = (MiniGitModel) model;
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
        // get your data from the model, if needed
        // then update this view here
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        Date date = new Date(System.currentTimeMillis());

        Text timeStampText = new Text("command executed on..." + dateFormat.format(date) + "\n");
        this.userFeedbackBar.getChildren().add(timeStampText);

        this.miniGitModel.getLastOutcome().ifPresent(outcome -> {
            this.appendTranslatedMessage(
                    outcome.messageKey(),
                    outcome.success(),
                    outcome.parameters().toArray()
            );
        });
    }

}
