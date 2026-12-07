package ch.supsi.minigit.frontend.cli;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.frontend.i18n.MessageProvider;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class ConsoleDialogs {

    public static final String LOCATION_KEY = "cli.repository.location";
    public static final String COMMAND_KEY = "cli.command.prompt";
    public static final String CONFIRM_KEY = "cli.unsaved.confirm";
    public static final String YES_KEY = "cli.answer.yes";
    public static final String LANGUAGE_KEY = "cli.preferences.language";
    public static final String PERSISTENCE_KEY = "cli.preferences.persistence";
    public static final String ABOUT_KEY = "dialog.about.content";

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

    public Function<PreferencesInfo, Optional<PreferencesInfo>> preferences(List<String> languageCodes,
                                                                            List<String> persistenceCodes) {
        return current -> {
            String language = this.ask(LANGUAGE_KEY, languageCodes, current.languageCode());
            if (language == null) {
                return Optional.empty();
            }
            String persistence = this.ask(PERSISTENCE_KEY, persistenceCodes, current.persistenceCode());
            if (persistence == null) {
                return Optional.empty();
            }
            return Optional.of(new PreferencesInfo(
                    language.isBlank() ? current.languageCode() : language.trim(),
                    persistence.isBlank() ? current.persistenceCode() : persistence.trim()));
        };
    }

    public Consumer<ApplicationInfo> about() {
        return info -> {
            this.console.println(info.name());
            this.console.println(this.messages.message(ABOUT_KEY, List.of(
                    info.release(),
                    String.join(", ", info.developers()),
                    info.clientBuildInfo().version(),
                    info.clientBuildInfo().buildDate(),
                    info.backendBuildInfo().version(),
                    info.backendBuildInfo().buildDate())));
        };
    }

    private String ask(String key) {
        return this.ask(key, List.of());
    }

    private String ask(String key, List<?> parameters) {
        this.console.println(this.messages.message(key, parameters));
        return this.console.readLine();
    }

    private String ask(String key, List<String> choices, String current) {
        return this.ask(key, List.of(String.join(", ", choices), current));
    }
}
