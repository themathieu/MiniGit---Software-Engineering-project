package ch.supsi.minigit.frontend.cli;

import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleFeedbackViewTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final ModelEventPublisher events = new ModelEventPublisher();

    private void subscribeView() {
        new ConsoleFeedbackView(
                new StreamConsole(new ByteArrayInputStream(new byte[0]), new PrintStream(output, true, StandardCharsets.UTF_8)),
                (key, parameters) -> key + parameters)
                .subscribeTo(events);
    }

    @Test
    void theOutcomeOfAnActionIsPrintedTranslated() {
        subscribeView();

        events.fireEvent(new OperationCompletedEvent(this, OperationOutcome.success("repository.saved", "project")));

        assertEquals("repository.saved[project]" + System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void aSuccessfulCommandPrintsItsOutputAndNoFeedback() {
        subscribeView();

        events.fireEvent(new CommandExecutedEvent(this, CommandResult.success(List.of("* main", "  dev"))));

        String expected = "* main" + System.lineSeparator() + "  dev" + System.lineSeparator();
        assertEquals(expected, output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void aFailedCommandPrintsItsLocalizedFeedback() {
        subscribeView();

        events.fireEvent(new CommandExecutedEvent(this,
                CommandResult.of(OperationOutcome.error("error.command.unknown", "foo"))));

        assertEquals("error.command.unknown[foo]" + System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
    }
}
