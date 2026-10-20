package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.i18n.MessageProvider;

import java.util.Objects;
import java.util.Optional;

public class CommandFeedback {

    private final MessageProvider messages;

    public CommandFeedback(MessageProvider messages) {
        this.messages = Objects.requireNonNull(messages, "messages cannot be null");
    }

    public Optional<String> feedbackFor(OperationOutcome outcome) {
        Objects.requireNonNull(outcome, "outcome cannot be null");
        if (outcome.success()) {
            return Optional.empty();
        }
        return Optional.of(messages.message(outcome.messageKey(), outcome.parameters()));


    }


}
