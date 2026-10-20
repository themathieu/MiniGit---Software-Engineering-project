package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CommandFeedbackTest {

    private final List<String> requestedKeys = new ArrayList<>();
    private final MessageProvider fakeMessages = (key, parameters) -> {
        requestedKeys.add(key);
        return key + ":" + parameters;
    };

    @Test
    void aSuccessfulCommandProducesNoOutput() {
        CommandFeedback feedback = new CommandFeedback(fakeMessages);

        Optional<String> output = feedback.feedbackFor(OperationOutcome.success("repository.created", "project"));

        assertTrue(output.isEmpty());
        assertTrue(requestedKeys.isEmpty(), "no message should be looked up for a success");
    }

    @Test
    void aFailedCommandProducesTheLocalizedMessageWithItsParameters() {
        CommandFeedback feedback = new CommandFeedback(fakeMessages);

        Optional<String> output = feedback.feedbackFor(OperationOutcome.error("error.name.invalid", "bad/name"));

        assertEquals("error.name.invalid:[bad/name]", output.orElseThrow());
        assertEquals(List.of("error.name.invalid"), requestedKeys);
    }

    @Test
    void aFailedCommandWithoutParametersIsTranslatedToo() {
        CommandFeedback feedback = new CommandFeedback(fakeMessages);

        Optional<String> output = feedback.feedbackFor(OperationOutcome.error("error.repository.none"));

        assertEquals("error.repository.none:[]", output.orElseThrow());
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new CommandFeedback(null));
        assertThrows(NullPointerException.class, () -> new CommandFeedback(fakeMessages).feedbackFor(null));
    }
}