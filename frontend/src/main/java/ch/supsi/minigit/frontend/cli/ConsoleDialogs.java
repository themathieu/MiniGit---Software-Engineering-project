package ch.supsi.minigit.frontend.cli;

import ch.supsi.minigit.frontend.i18n.MessageProvider;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class ConsoleDialogs {

    public static final String LOCATION_KEY = "cli.repository.location";
    public static final String COMMAND_KEY = "cli.command.prompt";
    public static final String CONFIRM_KEY = "cli.unsaved.confirm";
    public static final String YES_KEY = "cli.answer.yes";

    private final Console console;
    private final MessageProvider messages;

    public ConsoleDialogs(Console console, MessageProvider messages) {
        this.console = Objects.requireNonNull(console, "console cannot be null");
        this.messages = Objects.requireNonNull(messages, "messages cannot be null");
    }

    public Supplier<Optional<String>> repositoryLocation() {
        return () -> Optional.ofNullable(this.ask(LOCATION_KEY)).map(String::trim);
    }

    public Supplier<Optional<String>> command() {
        return () -> Optional.ofNullable(this.ask(COMMAND_KEY));
    }

    public BooleanSupplier discardUnsavedChangesConfirmation() {
        return () -> this.messages.message(YES_KEY)
                .equalsIgnoreCase(Objects.toString(this.ask(CONFIRM_KEY), "").trim());
    }

    private String ask(String key) {
        this.console.println(this.messages.message(key));
        return this.console.readLine();
    }
}
