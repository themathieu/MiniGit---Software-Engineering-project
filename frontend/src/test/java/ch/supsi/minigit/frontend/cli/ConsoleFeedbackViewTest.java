package ch.supsi.minigit.frontend.cli;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleFeedbackViewTest {

    @Test
    void theOutcomeOfAnActionIsPrintedTranslated() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ModelEventPublisher events = new ModelEventPublisher();
        new ConsoleFeedbackView(
                new StreamConsole(new ByteArrayInputStream(new byte[0]), new PrintStream(output, true, StandardCharsets.UTF_8)),
                (key, parameters) -> key + parameters)
                .subscribeTo(events);

        events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.success("repository.saved", "project")));

        assertEquals("repository.saved[project]" + System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
    }
}
