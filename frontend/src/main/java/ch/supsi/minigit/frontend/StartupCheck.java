package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.operation.RepositoryOperations;

import java.io.PrintStream;
import java.util.Objects;

// used by MainFx and MainCli before they show anything -> a client starts only when the persistence in use can be reached
public class StartupCheck {

    private final RepositoryOperations repositories;
    private final MessageProvider messages;
    private final PrintStream console;

    public StartupCheck(RepositoryOperations repositories, MessageProvider messages, PrintStream console) {
        this.repositories = Objects.requireNonNull(repositories, "repositories must not be null");
        this.messages = Objects.requireNonNull(messages, "messages must not be null");
        this.console = Objects.requireNonNull(console, "console must not be null");
    }

    public boolean passes() {
        OperationOutcome outcome = this.repositories.checkPersistence();
        if (outcome.isError()) {
            this.console.println(this.messages.message(outcome.messageKey(), outcome.parameters()));
        }
        return outcome.success();
    }
}
