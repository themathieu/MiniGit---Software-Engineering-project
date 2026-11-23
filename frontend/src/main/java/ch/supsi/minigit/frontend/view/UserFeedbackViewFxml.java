package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.i18n.CommandFeedback;
import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import ch.supsi.minigit.frontend.i18n.MessageProvider;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class UserFeedbackViewFxml implements UncontrolledFxView {

    private static final Color SUCCESS_COLOR = Color.DARKGREEN;
    private static final Color ERROR_COLOR = Color.RED;
    private static final Color OUTPUT_COLOR = Color.BLACK;

    private final MessageProvider messages;

    private final CommandFeedback commandFeedback;


    @FXML
    private ScrollPane userFeedbackBarContainerPane;

    @FXML
    private TextFlow userFeedbackBar;

    public UserFeedbackViewFxml(MessageProvider messages) {
        this.messages = Objects.requireNonNull(messages, "messages cannot be null");
        this.commandFeedback = new CommandFeedback(messages);
        FxmlViewLoader.load("/userfeedbackbar.fxml", this);
        this.userFeedbackBar.getChildren().add(new Text(messages.message("feedbackbar.welcome") + "\n"));
    }


    @Override
    public Node getNode() {
        return this.userFeedbackBarContainerPane;
    }



    public void appendTranslatedMessage(String key, boolean success, Object... parameters) {
        this.appendLine(this.messages.message(key, parameters == null ? List.of() : Arrays.asList(parameters)),
                success ? SUCCESS_COLOR : ERROR_COLOR);
    }

    @Override
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onOperationCompleted, OperationCompletedEvent.class);
        events.addObserver(this::onCommandExecuted, CommandExecutedEvent.class);
    }

    private void onOperationCompleted(OperationCompletedEvent event) {
        this.showOutcome(event.outcome());
    }

    private void onCommandExecuted(CommandExecutedEvent event) {
        this.showCommandResult(event.result());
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


    private void appendLine(String text, Color color) {
        Text textNode = new Text(text + "\n");
        textNode.setFill(color);
        this.userFeedbackBar.getChildren().add(textNode);
        this.userFeedbackBarContainerPane.setVvalue(1.0);
    }

}
