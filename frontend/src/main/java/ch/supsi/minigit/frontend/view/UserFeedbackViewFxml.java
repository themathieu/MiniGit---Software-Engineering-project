package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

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
    private TextArea userFeedbackBar;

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
        this.userFeedbackBar.appendText("\n");
        this.miniGitModel = (MiniGitModel) model;
    }

    @Override
    public Node getNode() {
        return this.userFeedbackBarContainerPane;
    }


    public void setLanguage(Locale newLanguage) {
        this.bundle = ResourceBundle.getBundle("i18n.messages", newLanguage);
    }

    public void appendTranslatedMessage(String key, Object... parameters) {
        String messageTemplate = this.bundle.getString(key);

        String formattedMessage = messageTemplate;
        if(parameters != null && parameters.length > 0) {
            formattedMessage = MessageFormat.format(messageTemplate, parameters);
        }

        this.userFeedbackBar.appendText(formattedMessage + "\n");
    }

    @Override
    public void update() {
        // get your data from the model, if needed
        // then update this view here
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        Date date = new Date(System.currentTimeMillis());
        this.userFeedbackBar.appendText("command executed on..." + dateFormat.format(date) + "\n");
        this.appendTranslatedMessage("repository.created", "TestRepo");
        this.appendTranslatedMessage("error.name.invalid", "nome-sbagliato!");
    }

}
