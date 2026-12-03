package ch.supsi.minigit.frontend.cli;

import ch.supsi.minigit.frontend.i18n.MessageProvider;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public class CliMenu {

    public static final String EXIT_CHOICE = "0";
    public static final String NO_REPOSITORY_KEY = "error.repository.none";

    private final List<MenuEntry> entries;
    private final BooleanSupplier activeRepository;
    private final MessageProvider messages;
    private final Console console;

    public CliMenu(List<MenuEntry> entries, BooleanSupplier activeRepository, MessageProvider messages, Console console) {
        this.entries = List.copyOf(Objects.requireNonNull(entries, "entries cannot be null"));
        this.activeRepository = Objects.requireNonNull(activeRepository, "activeRepository cannot be null");
        this.messages = Objects.requireNonNull(messages, "messages cannot be null");
        this.console = Objects.requireNonNull(console, "console cannot be null");
    }

    public void run() {
        while (true) {
            showMenu();
            String choice = this.console.readLine();
            if (choice == null || choice.trim().equals(EXIT_CHOICE)) {
                this.console.println(this.messages.message("cli.goodbye"));
                return;
            }
            handle(choice.trim());
        }
    }

    private void showMenu() {
        this.console.println("");
        this.console.println(this.messages.message("cli.menu.title"));
        for (int i = 0; i < this.entries.size(); i++) {
            this.console.println((i + 1) + ") " + this.messages.message(this.entries.get(i).labelKey()));
        }
        this.console.println(EXIT_CHOICE + ") " + this.messages.message("cli.menu.exit"));
        this.console.println(this.messages.message("cli.menu.prompt"));
    }

    private void handle(String choice) {
        int index;
        try {
            index = Integer.parseInt(choice) - 1;
        } catch (NumberFormatException e) {
            index = -1;
        }
        if (index < 0 || index >= this.entries.size()) {
            this.console.println(this.messages.message("cli.menu.invalid", List.of(choice)));
            return;
        }

        MenuEntry entry = this.entries.get(index);
        if (entry.requiresRepository() && !this.activeRepository.getAsBoolean()) {
            this.console.println(this.messages.message(NO_REPOSITORY_KEY));
            return;
        }
        entry.action().run();
    }
}