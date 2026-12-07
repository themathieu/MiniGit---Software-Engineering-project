package ch.supsi.minigit.frontend.cli;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
import ch.supsi.minigit.frontend.view.DataView;

import java.util.Objects;

public class ConsoleFeedbackView implements DataView {

    private final Console console;
    private final MessageProvider messages;

    public ConsoleFeedbackView(Console console, MessageProvider messages) {
        this.console = Objects.requireNonNull(console, "console cannot be null");
        this.messages = Objects.requireNonNull(messages, "messages cannot be null");
    }

    @Override
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onOperationCompleted, OperationCompletedEvent.class);
    }

    private void onOperationCompleted(OperationCompletedEvent event) {
        OperationOutcome outcome = event.outcome();
        this.console.println(this.messages.message(outcome.messageKey(), outcome.parameters()));
    }
}
