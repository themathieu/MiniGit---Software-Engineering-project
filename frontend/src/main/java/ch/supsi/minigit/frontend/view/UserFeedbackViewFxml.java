package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.interpreter.CommandFeedback;
import ch.supsi.minigit.frontend.interpreter.CommandResult;
import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventSource;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.text.MessageFormat;
import java.util.*;

public class UserFeedbackViewFxml implements UncontrolledFxView {

    private static final Color SUCCESS_COLOR = Color.DARKGREEN;
    private static final Color ERROR_COLOR = Color.RED;
    private static final Color OUTPUT_COLOR = Color.BLACK;

    private ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", Locale.getDefault());

    private final CommandFeedback commandFeedback = new CommandFeedback(this::translate);


    @FXML
    private ScrollPane userFeedbackBarContainerPane;

    @FXML
    private TextFlow userFeedbackBar;

    public UserFeedbackViewFxml() {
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
        this.appendLine(this.translate(key, parameters == null ? List.of() : Arrays.asList(parameters)),
                success ? SUCCESS_COLOR : ERROR_COLOR);
    }

    @Override
    public void subscribeTo(ModelEventSource events) {
        events.subscribe(OperationCompletedEvent.class, event -> this.showOutcome(event.outcome()));
        events.subscribe(CommandExecutedEvent.class, event -> this.showCommandResult(event.result()));
    }

    private void showOutcome(OperationOutcome outcome) {
        this.appendTranslatedMessage(outcome.messageKey(), outcome.success(), outcome.parameters().toArray());
    }

    private void showCommandResult(CommandResult result) {
        if (result.clearOutput()) {
            this.userFeedbackBar.getChildren().clear();
        }
        result.output().forEach(line -> this.appendLine(line, OUTPUT_COLOR));
        this.commandFeedback.feedbackFor(result.outcome())
                .ifPresent(message -> this.appendLine(message, ERROR_COLOR));
    }

    private String translate(String key, List<?> parameters) {
        String template = this.bundle.getString(key);
        if (parameters == null || parameters.isEmpty()) {
            return template;
        }
        return MessageFormat.format(template, parameters.toArray());
    }

    private void appendLine(String text, Color color) {
        Text textNode = new Text(text + "\n");
        textNode.setFill(color);
        this.userFeedbackBar.getChildren().add(textNode);
        this.userFeedbackBarContainerPane.setVvalue(1.0);
    }

}
